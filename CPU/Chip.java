package CPU;

// Sharp LR35902
public class Chip {
    public static final String NAME = "LR35902";
    public static final int MEMORY_SIZE = 0xFFFF + 1;
    public static final int HIGH_MEM_REGION = 0xFF00;

    private final Registers registers;
    private final int[] memory;

    public Chip () {
        registers = new Registers();
        memory = new int[MEMORY_SIZE];
    }

    public Chip (int A, int B, int PC, int F, int[] init_memory) {
        registers = new Registers();
        memory = new int[MEMORY_SIZE];

        registers.setA(A);
        registers.setB(B);
        registers.setF(F);
        registers.setPC(PC);
    
        for (int i = 0; i < init_memory.length; i++) {
            writeMemory(i, init_memory[i]);
        }
    }


    public int step() {
        int code = fetch8();
        Instruction instruction = Decoder.decode(code);
        execute(instruction);
        System.out.println("-----\n" + registers.toString() + "\n");
        return instruction.cycles();
    }

    // Mutates PC
    private int fetch8 () {
        int data = readMemory(registers.getPC());
        registers.setPC(registers.getPC() + 1);
        return data;
    }

    private int fetch16() {
        int byte1 = fetch8(), byte2 = fetch8();
        return byte1 | (byte2 << 8);
    }

    private int readMemory(int address) {
        return memory[address] & 0xFF;
    }

    private void writeMemory(int address, int value) {
        address &= (MEMORY_SIZE - 1);
        value &= 0xFF;
        memory[address] = value;
    }
 
    private void execute(Instruction inst) {
        switch (inst.operation()) {
            case Operation.NOP -> execute_NOP(inst);
            case Operation.ADD -> execute_ADD(inst);
            case Operation.ADC -> execute_ADC(inst);
            case Operation.SUB -> execute_SUB(inst);
            case Operation.SBC -> execute_SBC(inst);
            case Operation.AND -> execute_AND(inst);
            case Operation.XOR -> execute_XOR(inst);
            case Operation.OR  -> execute_OR(inst);
            case Operation.CP  -> execute_CP(inst);
            case Operation.LD -> execute_LD(inst);
            default -> throw new RuntimeException("Doesn't exist");
        };
    }

    private int readOperand(Operand operand) {
        return switch(operand) {
            //r8
            case Operand.A -> registers.getA();
            case Operand.B -> registers.getB();
            case Operand.C -> registers.getC();
            case Operand.D -> registers.getD();
            case Operand.E -> registers.getE();
            case Operand.H -> registers.getH();
            case Operand.L -> registers.getL();
            //r16
            case Operand.AF -> registers.getAF();
            case Operand.BC -> registers.getBC();
            case Operand.DE -> registers.getDE();
            case Operand.HL -> registers.getHL();
            case Operand.SP -> registers.getSP();
            // special case, fetch the signed only and handle it in LD
            case Operand.SP_PLUS_SIGNED_IMMEDIATE8 -> fetch8(); 
            case Operand.IMMEDIATE_8 -> fetch8();
            case Operand.IMMEDIATE_16 -> fetch16();
            case Operand.INDIRECT_HL -> readMemory(registers.getHL());
            case Operand.INDIRECT_HL_INC -> readMemory(registers.getHL(1));
            case Operand.INDIRECT_HL_DEC -> readMemory(registers.getHL(-1));
            case Operand.INDIRECT_BC -> readMemory(registers.getBC());
            case Operand.INDIRECT_DE -> readMemory(registers.getDE());
            case Operand.INDIRECT_C -> readMemory(HIGH_MEM_REGION + registers.getC());
            case Operand.SIGNED_IMMEDIATE8 -> (byte) fetch8();
            case Operand.INDIRECT_IMMEDIATE_8 -> readMemory(HIGH_MEM_REGION + fetch8());
            case Operand.INDIRECT_IMMEDIATE_16 -> readMemory(fetch16());
            default -> throw new RuntimeException("readOperand(" + operand.name() + ") not registered!");
        };
    }

    private void writeOperand(Operand operand, int value) {
        switch (operand) {
            //r8
            case Operand.A -> registers.setA(value);
            case Operand.B -> registers.setB(value);
            case Operand.C -> registers.setC(value);
            case Operand.D -> registers.setD(value);
            case Operand.E -> registers.setE(value);
            case Operand.H -> registers.setH(value);
            case Operand.L -> registers.setL(value);
            //r16
            case Operand.AF -> registers.setAF(value);
            case Operand.BC -> registers.setBC(value);
            case Operand.DE -> registers.setDE(value);
            case Operand.HL -> registers.setHL(value);
            case Operand.SP -> registers.setSP(value);
            //[r16]
            case Operand.INDIRECT_HL -> writeMemory(registers.getHL(), value);
            case Operand.INDIRECT_BC -> writeMemory(registers.getBC(), value);
            case Operand.INDIRECT_DE -> writeMemory(registers.getDE(), value);
            case Operand.INDIRECT_C -> writeMemory(HIGH_MEM_REGION + registers.getC(), value);
            //[n16]
            case Operand.INDIRECT_IMMEDIATE_16 -> writeMemory(fetch16(), value);
            // [HLI, HLD]
            case Operand.INDIRECT_HL_INC -> writeMemory(registers.getHL(1), value);
            case Operand.INDIRECT_HL_DEC -> writeMemory(registers.getHL(-1), value);
            // Other
            case Operand.INDIRECT_IMMEDIATE_8 -> writeMemory(HIGH_MEM_REGION + fetch8(), value);
            default -> throw new RuntimeException("writeOperand(" + operand.name() + ") not registered!");
        }
    }

    // Implementation Methods

    private void execute_NOP(Instruction inst) { }

    private void execute_ADD(Instruction inst) {
        ALUResult res = switch (inst.dest()) {
            case Operand.A -> ALU.add8(readOperand(inst.dest()), readOperand(inst.source()));
            case Operand.HL -> ALU.add16(readOperand(inst.dest()), readOperand(inst.source()));
            case Operand.SP -> ALU.addSP(readOperand(inst.dest()), (byte) readOperand(inst.source()));
            default -> throw new RuntimeException("Invalid ADD destination!");
        };
        boolean zero = switch (inst.dest()) {
            case Operand.A -> res.zero();
            case Operand.HL -> registers.getFlags().getZero();
            case Operand.SP -> false;
            default -> throw new RuntimeException("Invalid ADD destination!");
        };
        registers.setF(new Flags(zero, false, res.half_carry(), res.carry()).toInt());
        writeOperand(inst.dest(), res.value());
    }

    private void execute_ADC(Instruction inst) {
        boolean carry_flag = registers.getFlags().getCarry();
        ALUResult res = ALU.addc8(readOperand(inst.dest()), readOperand(inst.source()), carry_flag);
        registers.setF(new Flags(res.zero(), false, res.half_carry(), res.carry()).toInt());
        writeOperand(inst.dest(), res.value());
    }

    private void execute_SUB(Instruction inst) {
        ALUResult res = ALU.sub8(readOperand(inst.dest()), readOperand(inst.source()));
        registers.setF(new Flags(res.zero(), true, res.half_carry(), res.carry()).toInt());
        writeOperand(inst.dest(), res.value());
    }

    private void execute_SBC(Instruction inst) {
        boolean carry_flag = registers.getFlags().getCarry();
        ALUResult res = ALU.sbc8(readOperand(inst.dest()), readOperand(inst.source()), carry_flag);
        registers.setF(new Flags(res.zero(), true, res.half_carry(), res.carry()).toInt());
        writeOperand(inst.dest(), res.value());
    }

    private void execute_AND(Instruction inst) {
        ALUResult res = ALU.and8(readOperand(inst.dest()), readOperand(inst.source()));
        registers.setF(new Flags(res.zero(), false, res.half_carry(), res.carry()).toInt());
        writeOperand(inst.dest(), res.value());
    }

    private void execute_XOR(Instruction inst) {
        ALUResult res = ALU.xor8(readOperand(inst.dest()), readOperand(inst.source()));
        registers.setF(new Flags(res.zero(), false, res.half_carry(), res.carry()).toInt());
        writeOperand(inst.dest(), res.value());
    }

    private void execute_OR(Instruction inst) {
        ALUResult res = ALU.or8(readOperand(inst.dest()), readOperand(inst.source()));
        registers.setF(new Flags(res.zero(), false, res.half_carry(), res.carry()).toInt());
        writeOperand(inst.dest(), res.value());
    }

    private void execute_CP(Instruction inst) {
        ALUResult res = ALU.sub8(readOperand(inst.dest()), readOperand(inst.source()));
        registers.setF(new Flags(res.zero(), true, res.half_carry(), res.carry()).toInt());
    }

    private void execute_LD(Instruction inst) {
        if (inst.source() == Operand.SP_PLUS_SIGNED_IMMEDIATE8) {
            ALUResult res = ALU.addSP(registers.getSP(), (byte) readOperand(inst.source()));
            registers.setF(new Flags(false, false, res.half_carry(), res.carry()).toInt());
            writeOperand(inst.dest(), res.value());
            return;
        } else if (inst.source() == Operand.SP && inst.dest() == Operand.INDIRECT_IMMEDIATE_16) {
            int address = fetch16();
            int byte1 = registers.getSP() & 0xFF,
                byte2 = (registers.getSP() >> 8) & 0xFF;
            writeMemory(address, byte1);
            writeMemory(address + 1, byte2);
            return;
        }
        int copy = readOperand(inst.source());
        writeOperand(inst.dest(), copy);
    }

}   

package CPU;

public final class Decoder {
    private Decoder() {}

    private static Operand decodeR8 (int code) {
        return switch(code) {
            case 0 -> Operand.B;
            case 1 -> Operand.C;
            case 2 -> Operand.D;
            case 3 -> Operand.E;
            case 4 -> Operand.H;
            case 5 -> Operand.L;
            case 6 -> Operand.INDIRECT_HL;
            case 7 -> Operand.A;
            default -> throw new RuntimeException("Invalid code passed to decodeR8");
        };
    }

    private static Operand decodeR16 (int code) {
        return switch (code) {
            case 0 -> Operand.BC;
            case 1 -> Operand.DE;
            case 2 -> Operand.HL;
            case 3 -> Operand.SP;
            default -> throw new RuntimeException("Invalid code passed to decodeR16");
        };
    }

    private static Operand decodeR16mem (int code) {
        return switch (code) {
            case 0 -> Operand.INDIRECT_BC;
            case 1 -> Operand.INDIRECT_DE;
            case 2 -> Operand.INDIRECT_HL_INC;
            case 3 -> Operand.INDIRECT_HL_DEC;
            default -> throw new RuntimeException("Invalid code passed to decodeR16mem");
        };
    }

    private static Instruction decodeBlock0 (int code) {
        switch (code) {
            case 0: return new Instruction(Operation.NOP, null, null, 1, 1);
            case 7: break; // RLCA
            case 8: return new Instruction(Operation.LD, Operand.INDIRECT_IMMEDIATE_16, Operand.SP, 3, 5);
            case 15: break; //RRCA
            case 16: break; //STOP
            case 23: break; //RLA
            case 24: break; //JR IMM
            case 31: break; //RRA
            case 39: break; //DAA
            case 47: break; //CPL
            case 55: break; //SCF
            case 63: break; //CCF
        }
        switch(code & 0b1111) {
            case 0b0001: return new Instruction(Operation.LD, decodeR16((code >> 4) & 0b11), Operand.IMMEDIATE_16, 3, 3);
            case 0b0010: return new Instruction(Operation.LD, decodeR16mem((code >> 4) & 0b11), Operand.A, 1, 2);
            case 0b1010: return new Instruction(Operation.LD, Operand.A, decodeR16mem((code >> 4) & 0b11), 1, 2); 
            // TODO: other 4-bit codes
        };
        return switch (code & 0b111) {
            case 0b110 -> {
                Operand dest = decodeR8((code >> 3) & 0b111);
                yield new Instruction(Operation.LD, dest, Operand.IMMEDIATE_8, 2, dest == Operand.INDIRECT_HL ? 3 : 2);
            }
            default -> throw new RuntimeException("Unimplemented");
        };
    }

    private static Instruction decodeBlock1 (int code) { return null; }
    
    private static Instruction decodeBlock2 (int code) { 
        int op_code = (code >> 3) & 0b111, src = code & 0b111;
        Operand src_operand = decodeR8(src);
        Operation operation = switch(op_code) {
            case 0b000 -> Operation.ADD;
            case 0b001 -> Operation.ADC;
            case 0b010 -> Operation.SUB;
            case 0b011 -> Operation.SBC;
            case 0b100 -> Operation.AND;
            case 0b101 -> Operation.XOR;
            case 0b110 -> Operation.OR;
            case 0b111 -> Operation.CP;
            default -> throw new RuntimeException("Invalid group 2 opcode!");
        };
        int cycle_count = src_operand == Operand.INDIRECT_HL ? 2 : 1;
        return new Instruction(operation, Operand.A, src_operand, 1, cycle_count);
    }

    private static Instruction decodeBlock3 (int code) { return null; }

    public static Instruction decode (int code) {
        int block = code >> 6 & 0b11;
        return switch(block) {
            case 0 -> decodeBlock0(code);
            case 1 -> decodeBlock1(code);
            case 2 -> decodeBlock2(code);
            case 3 -> decodeBlock3(code);
            default -> throw new RuntimeException("Unimplemented!");
        };
    }
    
}

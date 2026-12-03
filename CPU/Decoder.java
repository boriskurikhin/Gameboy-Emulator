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

    private static Instruction decodeBlock0 (int code) { return null; }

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

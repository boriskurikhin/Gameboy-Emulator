package CPU;

public final class ALU {
    public static final int R8_MASK = 0xFF;
    public static final int R16_MASK = 0xFFFF;

    private ALU() {}

    // ADD
    public static ALUResult add8(int dest, int source) {
        return addc8(dest, source, false);
    }

    public static ALUResult add16(int dest, int source) {
        int raw_val = dest + source;
        int val = raw_val & R16_MASK;

        boolean zero = val == 0,
            carry = (dest & R16_MASK) + (source & R16_MASK) > R16_MASK,
            half_carry = ((R16_MASK >> 4) & dest) + ((R16_MASK >> 4) & source) > (R16_MASK >> 4);

        return new ALUResult(val, zero, half_carry, carry);
    }

    public static ALUResult addSP(int dest, byte source) {
        int raw_val = dest + source;
        int val = raw_val & R16_MASK;

        boolean zero = val == 0,
                carry = (dest & R8_MASK) + (source & R8_MASK) > R8_MASK,
                half_carry = ((R8_MASK >> 4) & dest) + ((R8_MASK >> 4) & source) > (R8_MASK >> 4);

        return new ALUResult(val, zero, half_carry, carry);
    }

    // ADC
    public static ALUResult addc8(int dest, int source, boolean carry_flag) {
        int carry_val = carry_flag ? 1 : 0;
        int raw_val = dest + source + carry_val;
        int val = raw_val & R8_MASK;

        boolean zero = val == 0,
                carry = (dest & R8_MASK) + (source & R8_MASK) + (carry_val & R8_MASK) > R8_MASK,
                half_carry = ((R8_MASK >> 4) & dest) + ((R8_MASK >> 4) & source) + ((R8_MASK >> 4) & carry_val) > (R8_MASK >> 4);

        return new ALUResult(val, zero, half_carry, carry);
    }

    //SUB
    public static ALUResult sub8 (int dest, int source) {
        return sbc8(dest, source, false);
    }

    //SBC
    public static ALUResult sbc8 (int dest, int source, boolean carry_flag) {
        int carry_val = carry_flag ? 1 : 0;
        int raw_val = dest - source - carry_val;
        int val = raw_val & R8_MASK;

        boolean zero = val == 0,
                carry = (source & R8_MASK) + (carry_val & R8_MASK) > (dest & R8_MASK),
                half_carry = ((R8_MASK >> 4) & source) + ((R8_MASK >> 4) & carry_val) > ((R8_MASK >> 4) & dest);

        return new ALUResult(val, zero, half_carry, carry);
    }
    
    //AND
    public  static ALUResult and8 (int dest, int source) {
        int val = (dest & source) & R8_MASK;
        boolean zero = val == 0;
        return new ALUResult(val, zero, true, false);
    }

    //XOR
    public  static ALUResult xor8 (int dest, int source) {
        int val = (dest ^ source) & R8_MASK;
        boolean zero = val == 0;
        return new ALUResult(val, zero, false, false);
    }

    //OR
    public  static ALUResult or8 (int dest, int source) {
        int val = (dest | source) & R8_MASK;
        boolean zero = val == 0;
        return new ALUResult(val, zero, false, false);
    }
}

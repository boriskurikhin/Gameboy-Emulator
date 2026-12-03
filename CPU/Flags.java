package CPU;

public class Flags {
    private final int MASK_ZERO = (1 << 7),
                      MASK_SUBTRACT = (1 << 6),
                      MASK_HALF_CARRY = (1 << 5),
                      MASK_CARRY = (1 << 4);
 
    private boolean zero, // 0x1000 0000
                    subtract, // 0x0100 0000
                    half_carry, // 0x0010 0000
                    carry; // 0x0001 0000

    public Flags() { }

    public Flags(boolean zero, boolean subtract, boolean half_carry, boolean carry) {
        this.zero = zero;
        this.subtract = subtract;
        this.half_carry = half_carry;
        this.carry = carry;
    }

    public int toInt() {
        int f = 0;
        if (zero) f |= MASK_ZERO;
        if (subtract) f |= MASK_SUBTRACT;
        if (half_carry) f |= MASK_HALF_CARRY;
        if (carry) f |= MASK_CARRY;
        return f;
    }

    public void setFromInt(int f) {
        zero = (f & MASK_ZERO) != 0;
        subtract = (f & MASK_SUBTRACT) != 0;
        half_carry = (f & MASK_HALF_CARRY) != 0;
        carry = (f & MASK_CARRY) != 0;
    }

    public boolean getZero() { 
        return zero;
    }

    public boolean getCarry() {
        return carry;
    }

    public boolean getSubtract() {
        return subtract;
    }

    public boolean getHalfCarry() {
        return half_carry;
    }
}

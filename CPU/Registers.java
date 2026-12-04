package CPU;

public class Registers {
    // 8-bit registers
    private int a, b, c, d, e, h, l;
    // 16-bit registers 
    private int sp, pc;
    // flags register
    private final Flags f;
    // other

    public Registers() {
        f = new Flags(false, false, false, false);
    }
    // 
    public int getA() { return a; }
    public int getB() { return b; }
    public int getC() { return c; }
    public int getD() { return d; }
    public int getE() { return e; }
    // public int getF() { return f.toInt(); }
    public Flags getFlags() { return f; }
    public int getH() { return h; }
    public int getL() { return l; }
    public int getSP() { return sp; }
    public int getPC() { return pc; }
    //
    public void setA(int val) { a = val & 0xFF; }
    public void setB(int val) { b = val & 0xFF; }
    public void setC(int val) { c = val & 0xFF; }
    public void setD(int val) { d = val & 0xFF; }
    public void setE(int val) { e = val & 0xFF; }
    public void setF(int val) { f.setFromInt(val & 0xFF); }
    public void setH(int val) { h = val & 0xFF; }
    public void setL(int val) { l = val & 0xFF; }
    public void setSP(int val) { sp = val & 0xFFFF; }
    public void setPC(int val) { pc = val & 0xFFFF; }
    //
    public int getAF() { return ((a << 8) | f.toInt()) & 0xFFFF; }
    public int getBC() { return ((b << 8) | c) & 0xFFFF; }
    public int getDE() { return ((d << 8) | e) & 0xFFFF; }
    public int getHL() { return ((h << 8) | l) & 0xFFFF; }
    public int getHL(int inc) {
        int value = getHL();
        setHL(value + inc);
        return value;
    }
    //
    public void setAF(int val) { 
        a = (val & 0xFF00) >> 8;
        f.setFromInt(val & 0xFF);
    }
    public void setBC(int val) { 
        b = (val & 0xFF00) >> 8;
        c = val & 0xFF;
    }
    public void setDE(int val) { 
        d = (val & 0xFF00) >> 8;
        e = val & 0xFF;
    }
    public void setHL(int val) { 
        h = (val & 0xFF00) >> 8;
        l = val & 0xFF;
    }
    public String toString() {
        return "" + 
               "A: " + getA() + " => 0x" +  Integer.toHexString(getA()) + "\n" +  
               "B: " + getB() + " => 0x" +  Integer.toHexString(getB()) + "\n" +  
               "C: " + getC() + " => 0x" +  Integer.toHexString(getC()) + "\n" +  
               "D: " + getD() + " => 0x" +  Integer.toHexString(getD()) + "\n" +   
               "E: " + getE() + " => 0x" +  Integer.toHexString(getE()) + "\n" +  
               "H: " + getH() + " => 0x" +  Integer.toHexString(getH()) + "\n" +  
               "L: " + getL() + " => 0x" +  Integer.toHexString(getL()) + "\n" +   
               "Flags(0x" + Integer.toHexString(getFlags().toInt()).toUpperCase() + "): " + 
                    ("z(" + (getFlags().getZero() ? '1' : '0')) + ") " + 
                    ("s(" + (getFlags().getSubtract() ? '1' : '0')) + ") " + 
                    ("h(" + (getFlags().getHalfCarry() ? '1' : '0')) + ") " +
                    ("c(" + (getFlags().getCarry() ? '1' : '0')) + ")\n" +
                "PC: " + getPC() + " => 0x" +  Integer.toHexString(getPC()) + "\n" +  
                "SP: " + getSP() + " => 0x" +  Integer.toHexString(getSP());
    }
}

package CPU;

public enum Operand {
    // 8 bit registers
    A, B, C, D, E, H, L,

    //16-bit registers 
    AF, BC, DE, HL, SP, PC,

    //in-direct memory address
    INDIRECT_HL,
    INDIRECT_BC,
    INDIRECT_DE,
    INDIRECT_C,

    SIGNED_IMMEDIATE8,
    SIGNED_IMMEDIATE16,
    IMMEDIATE_8,
    IMMEDIATE_16,

    NULL
}

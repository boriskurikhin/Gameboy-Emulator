package CPU;

public enum Operand {
    // 8 bit registers
    A, B, C, D, E, H, L,

    //16-bit registers 
    AF, BC, DE, HL, SP, PC,

    //in-direct memory address
    INDIRECT_HL,
    INDIRECT_HL_INC,
    INDIRECT_HL_DEC,
    INDIRECT_BC,
    INDIRECT_DE,
    INDIRECT_C,

    
    IMMEDIATE_8,
    SIGNED_IMMEDIATE8,
    INDIRECT_IMMEDIATE_8,

    SP_PLUS_SIGNED_IMMEDIATE8,

    IMMEDIATE_16,    
    INDIRECT_IMMEDIATE_16,

    NULL
}

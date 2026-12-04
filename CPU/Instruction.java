package CPU;

public record Instruction(Operation operation, Operand dest, Operand source, int length, int cycles) { }
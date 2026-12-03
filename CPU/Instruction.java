package CPU;

public final class Instruction {
    public final int cycles, length;
    public final Operation operation;
    public final Operand dest, source;

    public Instruction(
        Operation operation,
        Operand dest,
        Operand source,
        int length,
        int cycles
    ) {
        this.operation = operation;
        this.dest = dest;
        this.source = source;
        this.length = length;
        this.cycles = cycles;
    }
}

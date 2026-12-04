import CPU.Chip;

public class Emulator {
    /*
        Video: 240x160 TFT display and a proprietary 2D graphics engine often referred to as PPU (Picture Processing Unit)
        Audio: 2 PCM channels used to playback wave samples and 4 analog wave generator channels compatible with the Gameboy Color.
        Input: 10 Buttons
        4 Timers
        4 DMA (Direct Memory Access) channels
        Serial IO
        Z80-Like secondary CPU for backward compatibility with Game Boy Color games.
        Games are stored on cartridges called GamePaks and may contain additional hardware such as Flash memory, EEPROM, Real-time clock, gyroscope, solar sensor, vibration, etc.
    */
    public static final int WIDTH = 240;
    public static final int HEIGHT = 160;
    public static void main(String[] args) {
        // int[] data = new int[] {0x21, 0x00, 0xC0, 0x3E, 0x42, 0x06, 0x10, 0x80, 0x77, 0x4E};
        int[] data = {
            0x01, 0x00, 0xC1,
            0x11, 0x00, 0xC2,
            0x21, 0x00, 0xC0,
            0x31, 0xEF, 0xBE,

            0x3E, 0x42,
            0x02,
            0x12,
            0x22,

            0x36, 0x1F,
            0x86,
            0x32,

            0x2A,
            0x3A,
            0x0A,
            0x1A,

            0x08, 0x00, 0xC3,

            0x06, 0x12,
            0x0E, 0x34,
            0x16, 0x56,
            0x1E, 0x78,
            0x26, 0x9A,
            0x2E, 0xBC
        };
        Chip chip = new Chip(0, 0, 0, 0, data);
        int cycles = 0;
        for (int i = 0; i < 22; i++)
            cycles += chip.step();
        System.out.println("Cycles: " + cycles);
    }
}
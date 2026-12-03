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
        System.out.println("Hello, world!");
    }
}
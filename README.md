![banner.png](assets/banner.png)

# Spectra - Custom Audio Visualizer
> Note: This project is very much under active development. As such, current features are subject to change, and new features are in
> the works.
>
> Additionally, part of this project is powered by my audio interfacing library [Decibell](https://github.com/kkumar0999/decibell),
> and although it started off as an integrated part of this project, I'm also actively working to turn it into a standalone project.

Spectra is a custom desktop audio visualizer built in Java with Swing and FlatLaf that parses `.wav` files, computes FFT
frequency frames in the background, and animates real-time visuals.

## Background
In my sophomore year of high school, my math teacher gave us a project focused on modeling something in the real world with
trigonometry. When I first got the guidelines for the project, I was fully expecting to just model some random spinning disc
with a sine wave and just get it over with.

But then, I had an interesting thought: since sound travels as a wave, and we can model it as such, could I write a program to
take an audio file and generate a sinusoidal function that represents it? That spark inspired the audio part of that project,
which you can find, alongside its findings, [here](https://github.com/kkumar0999/soundwaves-trig-project).

In any case, that project inherently led to this one. (Which, if you think about it, is really just a really cool application of the digital signal
processing math used in the original project!) This repository contains the code for Spectra and details about the project
(which you're reading right now).

## Features
- **WAV File Loading (Chooser & Drag-and-Drop):** Open `.wav` files through a file dialog or drag files straight onto the window, with `.wav` extension checking and error handling.
- **Custom WAV Parsing & FFT Precomputation:** Parses `.wav` audio data, runs FFT analysis (512-sample window) across 96 bands, and precomputes frame data in the background with SwingWorker so the UI stays responsive even for longer audio files (like 30 minutes).
- **Smooth Real-Time Animation:** Interpolates bar/spectrum values with exponential smoothing (18.0f attack/decay) and amplitude scaling for steady, non-erratic motion.
- **Playback & Timeline Controls:** Play/pause controls, timeline slider scrubbing/seeking, live current/total time formatting, and a top display showing the active file.
- **Visualizer Modes & Rainbow Toggle:** Fun features like different visualizer modes and rainbow coloring.
- **Swing/FlatLaf Desktop UI:** Styled with Java Swing and FlatLaf (`flatlaf-3.8.jar`) for a clean dark desktop look.

## Future Additions
- **New Visualizer Modes:** Finish implementing `drawCircle` for radial audio visuals, alongside possibly adding other modes as well.
- **Audio Analytics:** Utilize the full potential of the audio parser by adding in a debug mode or analytics mode for extra audio information.
- **Video Export (FFmpeg):** Support rendering visuals and audio into exported video files.
- **Broader Audio Support & Decibell:** Expand format/encoding support and continue decoupling audio handling into [Decibell](https://github.com/kkumar0999/decibell).
- **QoL Features:** Features such as being able to load in recently played songs to improve user convenience.
- **Code & Setup Polish:** Clean up shared file-loading helpers, add stronger error guards, and reorganize code.
- **Improving Performance:** Add performance benchmarks to look for other places to improve performance, such as adding safe and unsafe references for audio parser data.
- **Documentation:** Add detailed documentation for project building, as well as the actual code itself.
- **Packaging Full Release:** Turn Spectra into a fully-fledged, downloadable app with a standalone release for easier distribution.

## Project Structure
- `assets/` - Assets for README
- `experiments/` - Experimental source files for getting familiar with parser ideas
- `libs/` - External libraries
- `resources/icons/` - Icons used in application
- `src/io/github/kkumar0999/audiovisualizer` - Source code files
  - `audio/` - WAV/RIFF parsing and audio sample data wrappers
  - `gui/` - GUI and visualizer code
  - `util/` - Utility classes for audio parser
- `LICENSE` - MIT License
- `README.md` - This file

## Getting Started
> Note: This section is currently a stub, and more detailed requirements and instructions will be added in the future.

### Prerequisites
- Java Development Kit (JDK 25+) installed
- FlatLaf JAR in `libs/` (such as `flatlaf-3.8.jar`)

### Building and Running
1. Clone the repository.
2. Compile the sources under `src/` with `libs/flatlaf-3.8.jar` on the classpath (or open the project in IntelliJ IDEA and run your main class).
3. Launch the main entry point and load a `.wav` file via the file chooser or drag-and-drop.

## License
This project is open source and available under the MIT License. For more information, refer to the [LICENSE](LICENSE) file.
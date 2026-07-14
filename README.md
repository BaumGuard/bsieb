# Betriebssystem im Eigenbau (Own operating system)

This is a little operating system for the IA32 and x86 architecture which I wrote as part of a university course about how to create an operating system from scratch.

It is written in Java and can be compiled using the SJC compiler developed by Stefan Frenz. Of course Java isn't really the go-to language for creating operating systems but the SJC compiler offers a class called `MAGIC` which can be used to access addresses in memory directly and insert machine code to e.g. access CPU register which would otherwise not be possible in pure Java. The SJC compiler compiles the source code directly to native machine code instead of byte code.

## Implemented features

This experimental OS is not like a full-blown operating system such as Linux, Windows or MacOS but was rather intended to learn how virtual memory, interrupts, IO, graphics cards, etc. work.

Below is a list of the features currently implemented.

- Virtual Memory (Paging)

- Text output in the VGA mode with a simple text editor

- Memory allocation (`new` keyword in Java) and garbage collection

- Interrupts (e.g. for communicating with the mouse and keyboard)

- Keyboard and mouse driver

- PCI device scan

- Stacktrace output for debugging

- Task scheduler to pass input data to programs

- Fractal zoomer as a special feature to explore mouse control and GUI programming

## How to compile and run

In order to run the operating system it is necessary to install `qemu` on your system first. It is available in the repositories of most Linux distributions.

There is already a bootable image (`BOOT_FLP.IMG`) and an executable of the compiler (`compile`) present in the folder.

If you want to compile the OS yourself you can use the build script:

```bash
./build.sh run
```

When you start the OS in qemu you should see how the Mandelbrot set gets rendered after which a little GUI is shown on the bottom of the window. Click once inside the window and you should be able to move the mouse cursor around. In order to zoom into the fractal just move the cursor to the position at which you wish to zoom in, then click and wait for the fractal to get rendered again. To zoom out hit the right mouse key. You can choose between the fractal types *Mandelbrot set*, *Multibrot 3* and *Burning Ship* and between different color scales. Furthermore, you can also set the maximum number of iterations and decimation to reduce the resolution and therefore render the image faster. The slider in the top left also allows you to set the zoom speed.

### Using other features of the operating sysem

In the source file `src/kernel/Kernel.java` there are multiple code blocks for running different features of the operating system. Just uncomment the block you wish to execute and compile/run the OS as described above. Make sure to only have one of the code blocks uncommented as it might not work otherwise.



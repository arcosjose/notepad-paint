# Java Text & Image Utility

Simple Java Swing desktop application to view/edit text files and do basic image editing/drawing.

## What it does

- **Text tab:** Open, edit, and save `.txt` files.
- **Image tab:** 
  - Open images (`.png`, `.jpg`).
  - Freehand drawing with mouse.
  - Draw quick shapes (Circle, Square, Line).
  - Undo support for recent actions.
  - Save modified images as `.png`.

## Project Structure

- `Menu.java` - Main window and text file handler.
- `Imagen.java` - Drawing window containing the `Lienzo` canvas panel.

## How to run

Requirements: JDK 17+

### From terminal:
```bash
# Compile
javac -d bin src/menu/xd/*.java

# Run
java -cp bin menu.xd.Menu

Or just open the project in NetBeans / VS Code and run Menu.java.
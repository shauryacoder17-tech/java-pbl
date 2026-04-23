# Java PBL Project

## Environment
- **JDK**: Microsoft OpenJDK 21 (`C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot`)
- **JAVA_HOME**: Set in User environment variables
- **Build**: Manual `javac` via scripts

## Project Structure
```
java pbl/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── javapbl/
│                   └── Main.java        ← Entry point
├── out/
│   └── classes/                         ← Compiled .class files
├── lib/                                 ← Add external JARs here
├── .vscode/
│   ├── settings.json
│   ├── tasks.json
│   └── launch.json
├── compile.bat                          ← Run to compile
└── run.bat                              ← Run to execute
```

## How to Run

### Option 1: Batch scripts (easiest)
```
Double-click compile.bat → then double-click run.bat
```

### Option 2: VS Code
- **Build**: `Ctrl+Shift+B` → "Compile Java"
- **Run**: Open `Main.java` → Click ▶ Run button (requires Java extension pack)

### Option 3: Terminal
```powershell
$env:Path = "C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot\bin;$env:Path"
javac -d out\classes src\main\java\com\javapbl\Main.java
java -cp out\classes com.javapbl.Main
```

## Recommended VS Code Extension
Install: **Extension Pack for Java** (by Microsoft)
- ID: `vscjava.vscode-java-pack`
- Gives you: IntelliSense, debugger, run buttons inline

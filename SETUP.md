# 🚀 Setup Guide - AI Chatbot

This guide will help you set up and run the AI Chatbot application on your system.

## 📋 Prerequisites

### Required Software
1. **Java 17 or higher** - [Download from Adoptium](https://adoptium.net/)
2. **Maven 3.6 or higher** - [Download from Apache](https://maven.apache.org/download.cgi)

### System Requirements
- **Operating System**: Windows 10/11, macOS, or Linux
- **Memory**: Minimum 4GB RAM (8GB recommended)
- **Storage**: At least 1GB free space
- **Network**: Internet connection for downloading dependencies

## 🔧 Installation Steps

### Step 1: Install Java 17

1. **Download Java 17**
   - Go to [Adoptium](https://adoptium.net/)
   - Download the appropriate version for your OS
   - Run the installer and follow the setup wizard

2. **Verify Java Installation**
   ```bash
   java -version
   ```
   You should see output like:
   ```
   openjdk version "17.0.x" 2023-xx-xx
   OpenJDK Runtime Environment (build 17.0.x+x)
   OpenJDK 64-Bit Server VM (build 17.0.x+x, mixed mode, sharing)
   ```

### Step 2: Install Maven

1. **Download Maven**
   - Go to [Apache Maven](https://maven.apache.org/download.cgi)
   - Download the latest binary zip file
   - Extract to a directory (e.g., `C:\Program Files\Apache\maven`)

2. **Set Environment Variables**
   - Add Maven to your system PATH
   - Windows: Add `C:\Program Files\Apache\maven\bin` to PATH
   - macOS/Linux: Add to `~/.bash_profile` or `~/.zshrc`

3. **Verify Maven Installation**
   ```bash
   mvn -version
   ```

### Step 3: Clone and Setup Project

1. **Clone the repository** (if using git)
   ```bash
   git clone <repository-url>
   cd ai-chatbot
   ```

2. **Or download the project files** to a directory

## 🏃‍♂️ Running the Application

### Method 1: Using the Batch File (Windows)
1. Double-click `run.bat`
2. The script will check your setup and run the application

### Method 2: Using Maven Commands

1. **Build the project**
   ```bash
   mvn clean compile
   ```

2. **Run the application**
   ```bash
   mvn javafx:run
   ```

### Method 3: Build and Run JAR

1. **Build the executable JAR**
   ```bash
   mvn clean package
   ```

2. **Run the JAR file**
   ```bash
   java -jar target/ai-chatbot-1.0.0.jar
   ```

## 🎯 First Run

When you first run the application:

1. **Wait for initialization** - The AI engine loads NLP models (may take 30-60 seconds)
2. **Welcome message** - You'll see a greeting from the AI
3. **Start chatting** - Type your first message and press Enter

## 🔧 Troubleshooting

### Common Issues

#### 1. "Java not found" error
**Solution**: Install Java 17 and add to PATH
```bash
# Check if Java is installed
java -version

# If not found, install Java 17
# Windows: Download from Adoptium and run installer
# macOS: brew install openjdk@17
# Linux: sudo apt install openjdk-17-jdk
```

#### 2. "Maven not found" error
**Solution**: Install Maven and add to PATH
```bash
# Check if Maven is installed
mvn -version

# If not found, download and install Maven
# Add to PATH environment variable
```

#### 3. "JavaFX modules not found" error
**Solution**: This is handled by the Maven JavaFX plugin
```bash
# Make sure you're using the correct command
mvn javafx:run
```

#### 4. "OutOfMemoryError" during startup
**Solution**: Increase JVM memory
```bash
# Add to your run command
mvn javafx:run -Dargs="-Xmx2g"
```

#### 5. Slow startup (NLP model loading)
**Solution**: This is normal for first run
- The Stanford CoreNLP models are large (~500MB)
- Subsequent runs will be faster
- Models are cached after first load

### Performance Tips

1. **First Run**: Be patient during initial startup (30-60 seconds)
2. **Memory**: Ensure you have at least 4GB RAM available
3. **Storage**: Keep at least 1GB free for models and logs
4. **Network**: Good internet connection for downloading dependencies

## 📁 Project Structure

```
ai-chatbot/
├── src/
│   ├── main/
│   │   ├── java/com/codealpha/chatbot/
│   │   │   ├── ai/           # AI engine
│   │   │   ├── nlp/          # Natural language processing
│   │   │   ├── ml/           # Machine learning
│   │   │   ├── knowledge/    # Knowledge base
│   │   │   ├── response/     # Response generation
│   │   │   └── *.java        # Main classes
│   │   └── resources/
│   │       ├── fxml/         # GUI layouts
│   │       └── css/          # Styling
│   └── test/                 # Unit tests
├── pom.xml                   # Maven configuration
├── README.md                 # Project documentation
├── SETUP.md                  # This setup guide
├── run.bat                   # Windows run script
└── .gitignore               # Git ignore rules
```

## 🧪 Testing

Run the test suite:
```bash
mvn test
```

## 📊 Monitoring

### Logs
- Application logs: `logs/chatbot.log`
- Console output: Real-time in terminal
- Log level: INFO (configurable in `logback.xml`)

### Performance Metrics
- Click "Stats" button in the GUI
- View AI engine statistics
- Monitor knowledge base size

## 🔄 Updates

To update the application:
1. Pull latest changes (if using git)
2. Run `mvn clean compile`
3. Run `mvn javafx:run`

## 🆘 Support

If you encounter issues:

1. **Check logs**: Look at `logs/chatbot.log`
2. **Verify setup**: Run `java -version` and `mvn -version`
3. **Check memory**: Ensure sufficient RAM is available
4. **Network**: Verify internet connection for dependencies

## 🎉 Success!

Once the application starts successfully, you should see:
- A modern GUI window with gradient background
- Welcome message from the AI
- Input field ready for your messages
- Status bar showing "Ready to chat"

Happy chatting! 🤖✨ 
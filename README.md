# 🤖 AI Chatbot - Professional Java Application

A sophisticated Java-based AI chatbot with Natural Language Processing (NLP), Machine Learning capabilities, and a modern JavaFX GUI. Built for interactive communication with professional-grade features.

## ✨ Features

### 🧠 AI Capabilities
- **Natural Language Processing (NLP)** using Stanford CoreNLP
- **Machine Learning Engine** for intent classification
- **Knowledge Base** with FAQ training and retrieval
- **Sentiment Analysis** for contextual responses
- **Pattern Matching** for common conversation scenarios

### 🎨 Professional GUI
- **Modern JavaFX Interface** with gradient backgrounds
- **Real-time Chat Interface** with message bubbles
- **Typing Indicators** and smooth animations
- **Training Mode** for teaching new responses
- **Statistics Dashboard** for AI performance metrics
- **Custom Window Controls** (minimize, close)

### 🔧 Technical Features
- **Asynchronous Processing** for non-blocking UI
- **JSON-based Knowledge Persistence**
- **Modular Architecture** with clean separation of concerns
- **Comprehensive Logging** with SLF4J
- **Error Handling** and graceful degradation

## 🚀 Quick Start

### System Requirements

**Required:**
- **Java Development Kit (JDK) 17 or higher** (not just JRE)
- **Apache Maven 3.6 or higher**
- **Windows/Linux/macOS** (tested on Windows 10)
- **Minimum 4GB RAM** (8GB recommended for better NLP performance)
- **Internet connection** (for initial dependency downloads)

**Check Your Installation:**
```bash
java -version    # Should show JDK 17+ (not just JRE)
mvn -version     # Should show Maven 3.6+
```

### Installation & Setup

1. **Clone or Download the Project**
   ```bash
   git clone <repository-url>
   cd task-2Artificial ntelligenceChatbot
   ```

2. **Automatic Setup (Recommended)**
   
   **Windows:**
   ```bash
   # Double-click run.bat or use command line:
   .\run.bat
   ```
   
   **Manual Setup:**
   ```bash
   # Clean and compile
   mvn clean compile
   
   # Run the application
   mvn javafx:run
   ```

### Alternative Run Methods

**Method 1: Maven Command (Recommended)**
```bash
mvn javafx:run
```

**Method 2: Using run.bat (Windows)**
```bash
.\run.bat
```

**Method 3: Build JAR and Run**
```bash
mvn clean package
java --module-path "path/to/javafx/lib" --add-modules javafx.controls,javafx.fxml -jar target/ai-chatbot-1.0.0.jar
```

## 🎯 Usage Guide

### Basic Chat
1. Launch the application
2. Type your message in the input field
3. Press Enter or click "Send"
4. The AI will process and respond

### Training Mode
1. Click "Training Mode" to enable training
2. Enter a question and expected answer
3. Click "Train" to teach the AI
4. The AI will learn and improve responses

### Statistics
- Click "Stats" to view AI performance metrics
- Monitor knowledge entries, training data, and processed messages

## 🏗️ Architecture

### Core Components

```
src/main/java/com/codealpha/chatbot/
├── ai/
│   └── AIEngine.java              # Main AI orchestrator
├── nlp/
│   ├── NLPProcessor.java          # Natural Language Processing
│   ├── NLPResult.java            # NLP processing results
│   └── Intent.java               # Intent classification
├── ml/
│   └── MachineLearningEngine.java # Machine Learning engine
├── knowledge/
│   ├── KnowledgeBase.java        # FAQ and knowledge management
│   ├── KnowledgeEntry.java       # Individual knowledge items
│   └── KnowledgeResponse.java    # Knowledge responses
├── response/
│   └── ResponseGenerator.java     # Final response generation
└── ChatbotController.java        # GUI controller
```

### Data Flow
1. **User Input** → GUI Controller
2. **NLP Processing** → Tokenization, POS tagging, sentiment analysis
3. **Intent Classification** → ML engine determines user intent
4. **Knowledge Retrieval** → Search for relevant responses
5. **Response Generation** → Combine all results into final response
6. **GUI Update** → Display response with animations

## 🎨 GUI Features

### Design Elements
- **Gradient Backgrounds** for modern appearance
- **Message Bubbles** with different styles for user/bot
- **Smooth Animations** for message appearance
- **Typing Indicators** with animated dots
- **Responsive Layout** that adapts to window size

### Interactive Elements
- **Draggable Window** (click and drag title bar)
- **Custom Window Controls** (minimize, close)
- **Training Panel** (expandable for AI training)
- **Status Bar** with real-time updates

## 🔧 Configuration

### Maven Dependencies
- **JavaFX 17.0.2** - GUI framework
- **Stanford CoreNLP 4.5.4** - NLP processing
- **Jackson 2.15.2** - JSON processing
- **SLF4J + Logback** - Logging framework
- **JUnit 5** - Testing framework

### File Structure
```
src/
├── main/
│   ├── java/com/codealpha/chatbot/
│   │   ├── ai/           # AI engine components
│   │   ├── nlp/          # Natural language processing
│   │   ├── ml/           # Machine learning
│   │   ├── knowledge/    # Knowledge base
│   │   ├── response/     # Response generation
│   │   └── *.java        # Main classes
│   └── resources/
│       ├── fxml/         # GUI layout files
│       └── css/          # Styling files
└── test/                 # Unit tests
```

## 🧪 Testing

Run tests with:
```bash
mvn test
```

## 📊 Performance

### AI Capabilities
- **Response Time**: < 500ms for typical queries
- **Accuracy**: High confidence responses for trained scenarios
- **Scalability**: Modular design allows easy expansion
- **Memory Usage**: Efficient with lazy loading of NLP models

### GUI Performance
- **Smooth Animations**: 60 FPS animations
- **Responsive UI**: Non-blocking async operations
- **Memory Efficient**: Proper cleanup and resource management

## 🔮 Future Enhancements

### Planned Features
- **Voice Recognition** - Speech-to-text input
- **Text-to-Speech** - Audio responses
- **Multi-language Support** - Internationalization
- **Plugin System** - Extensible functionality
- **Cloud Integration** - Remote knowledge base
- **Advanced ML Models** - Deep learning integration

### Technical Improvements
- **Database Integration** - Persistent storage
- **API Endpoints** - RESTful services
- **Web Interface** - Browser-based access
- **Mobile App** - Android/iOS versions

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙏 Acknowledgments

- **Stanford NLP Group** for CoreNLP
- **JavaFX Team** for the GUI framework
- **Open Source Community** for various libraries

---

**Built with ❤️ using Java, JavaFX, and AI technologies** 
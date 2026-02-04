🚀 VelocityMatch - High Frequency Trading Engine (HFT)

![Java](https://img.shields.io/badge/Java-25%20(LTS)-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-LMAX%20Disruptor-green?style=for-the-badge)
![Performance](https://img.shields.io/badge/Latency-Microseconds-blue?style=for-the-badge)

> **[ENGLISH]** A high-performance, low-latency Limit Order Book (Matching Engine) built with **Java 25**. Designed to process financial transactions with minimal latency using the LMAX Disruptor pattern and **Zero Garbage Collection** techniques.

> **[PORTUGUÊS]** Um motor de casamento de ordens (Bolsa de Valores) de alta performance e baixa latência construído com **Java 25**. Projetado para processar transações financeiras usando o padrão LMAX Disruptor e técnicas de **Zero Garbage Collection**.

---

## ⚡ Performance Benchmark

Based on local stress tests executed on a development machine:

| Metric | Result |
| :--- | :--- |
| **Throughput** | **~390,000 orders/second** (Adjusted) |
| **Volume** | 1 Million orders processed in < 2.6s |
| **GC Pauses** | ~0ms (Zero Allocation Hot Path) |

---

## 🛠 Technology Stack (Tecnologias)

* **Core:** Java 25 (Latest LTS)
* **Concurrency:** LMAX Disruptor (Ring Buffer Pattern)
* **Testing:** JUnit 5
* **Architecture:** Event Sourcing & In-Memory Processing

## 🧠 Key Concepts & Engineering (Engenharia e Conceitos)

### 1. LMAX Disruptor (The Ring Buffer)
Instead of using traditional `BlockingQueue` which suffers from thread contention (locks), this project uses a **Ring Buffer**. This allows for lock-free communication between the Producer (API) and the Consumer (Matching Engine), maximizing CPU cache locality.

> *Em vez de filas tradicionais com bloqueios (locks), usamos um Ring Buffer. Isso permite comunicação sem travas entre o Produtor e o Consumidor, maximizando o uso do Cache L1/L2 da CPU.*

### 2. Zero Garbage Collection (Zero GC)
In HFT, a "Stop-the-world" GC pause of 10ms can cost millions.
* **Object Pooling:** The `Order` objects are pre-allocated at startup inside the Ring Buffer.
* **Mutability:** We reuse the same instances for millions of transactions, preventing the Garbage Collector from triggering during trading hours.

> *Em HFT, uma pausa do Garbage Collector é inaceitável. Pré-alocamos os objetos na memória e reutilizamos as mesmas instâncias para milhões de transações, garantindo que o GC não rode durante o pregão.*

### 3. Java 25 Optimization
Leveraging the latest JVM improvements required by modern financial infrastructure.

---

## 💻 How to Run (Como Rodar)

### Prerequisites
* JDK 25 installed.
* Maven 3.8+.

### Running the Engine
```bash
# Clone the repository
git clone [https://github.com/YOUR-USERNAME/velocity-match.git](https://github.com/YOUR-USERNAME/velocity-match.git)

# Build the project
mvn clean install

# Run the Application
mvn exec:java -Dexec.mainClass="com.velocitymatch.VelocityMatchApplication"
Running Tests
Bash
mvn test
📂 Project Structure
Plaintext
src/main/java/com/velocitymatch
├── model
│   ├── Order.java         # Mutable Event Object (Zero GC)
│   ├── OrderFactory.java  # Pre-allocates memory
│   └── OrderSide.java     # Buy/Sell Enum
├── service
│   ├── MatchingEngine.java # The Core Logic (O(1) execution mostly)
│   └── OrderProducer.java  # High-speed data ingestion
└── VelocityMatchApplication.java # Entry point & Configuration
👤 Author
Luis Castelo

Software Engineer | Java Specialist | High Performance Computing

LinkedIn
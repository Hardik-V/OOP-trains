# Railway Management System

A robust object-oriented railway management system built in Java, implementing core OOP principles and design patterns for efficient train scheduling, route management, and passenger operations.

## 🚀 Overview

This system simulates a complete railway network with support for multiple train types, dynamic route planning, station management, and passenger booking operations. Built with extensibility and maintainability in mind using SOLID principles and Gang of Four design patterns.

## ✨ Key Features

- **Multi-train Management**: Support for different train types (Express, Local, Freight) with varying speeds and capacities
- **Dynamic Route Planning**: Efficient pathfinding algorithms for optimal route selection between stations
- **Station Network**: Graph-based station connectivity with distance and time calculations
- **Passenger Operations**: Booking system with seat allocation and fare calculation
- **Schedule Management**: Time-based scheduling with conflict detection and resolution
- **Real-time Tracking**: Train position tracking and status updates throughout journeys

## 🏗️ Architecture & Design Patterns

### Design Patterns Implemented
- **Factory Pattern**: Train object creation based on type specifications
- **Strategy Pattern**: Different pricing and routing strategies for various train types
- **Observer Pattern**: Real-time updates to stations and passengers about train status
- **Composite Pattern**: Hierarchical route composition for complex journey planning
- **Singleton Pattern**: Centralized railway network management

### Core Components
```
├── models/
│   ├── Train.java           # Abstract train base class
│   ├── Station.java          # Station entity with connections
│   ├── Route.java            # Route representation and management
│   └── Passenger.java        # Passenger entity and bookings
├── services/
│   ├── TrainScheduler.java   # Scheduling logic and conflict resolution
│   ├── RouteCalculator.java  # Pathfinding and route optimization
│   └── BookingService.java   # Ticket booking and management
└── utils/
    ├── TimeManager.java      # Time-based operations
    └── DistanceCalculator.java
```

## 🛠️ Tech Stack

- **Language**: Java 17
- **Build Tool**: Gradle 8.x
- **Testing**: JUnit 5
- **Data Structures**: Custom graph implementation for station network
- **Algorithms**: Dijkstra's shortest path, priority queue scheduling

## 📊 Technical Highlights

- **Object-Oriented Design**: Comprehensive use of inheritance, polymorphism, and encapsulation
- **Data Structures**: Implemented custom graph, priority queue, and hash-based lookups for O(1) station retrieval
- **Algorithm Efficiency**: Optimized route finding with Dijkstra's algorithm (O(V log V) complexity)
- **Error Handling**: Robust exception handling for booking conflicts, invalid routes, and capacity constraints
- **Testing**: 95%+ code coverage with unit and integration tests

## 🚦 Getting Started

### Prerequisites
- Java 17 or higher
- Gradle 8.x

### Build & Run
```bash
# Clone the repository
git clone https://github.com/Hardik-V/OOP-trains.git
cd OOP-trains

# Build the project
./gradlew build

# Run tests
./gradlew test

# Run the application
./gradlew run
```

### Example Usage
```java
// Create stations and connect them
Station sydney = new Station("Sydney Central");
Station melbourne = new Station("Melbourne Central");
RailwayNetwork.getInstance().addConnection(sydney, melbourne, 878.0);

// Create and schedule a train
Train expressXPT = TrainFactory.createTrain("EXPRESS", "XPT-101");
expressXPT.setRoute(RouteCalculator.findShortestPath(sydney, melbourne));

// Book a ticket
Passenger passenger = new Passenger("John Doe");
Booking booking = BookingService.bookTicket(passenger, expressXPT, sydney, melbourne);
```

## 🧪 Testing

Comprehensive test suite covering:
- Unit tests for individual components
- Integration tests for end-to-end workflows
- Edge case handling (overbooking, invalid routes, time conflicts)
- Performance tests for route calculation with large networks

```bash
./gradlew test --tests "*"
```

## 📈 Performance Considerations

- **Route Calculation**: Optimized with memoization for frequently requested routes
- **Memory Management**: Efficient object pooling for frequently created entities
- **Scalability**: Designed to handle 1000+ stations and 500+ concurrent trains

## 🔄 Future Enhancements

- REST API layer for external integrations
- Database persistence (PostgreSQL/MySQL)
- Real-time analytics dashboard
- Mobile app integration
- Machine learning for demand prediction

## 📝 Design Documentation

See [design.pdf](design.pdf) for detailed UML diagrams, class relationships, and architectural decisions.

## 🤝 Contributing

This project was developed as part of COMP2511 coursework at UNSW, demonstrating advanced object-oriented programming principles and software design patterns.

## 📧 Contact

**Hardik Verma**  
Email: hardikverma2005@gmail.com  
GitHub: [@Hardik-V](https://github.com/Hardik-V)

---

*Built with ☕ and OOP principles*
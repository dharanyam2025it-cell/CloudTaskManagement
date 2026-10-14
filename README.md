# CloudTask — Scalable Real-Time Task Management Infrastructure

> **Zero Origin Hackathon — Problem Statement 5: Scalable Real-Time Application Infrastructure**  
> *A production-grade, horizontally scalable, load-balanced, and fully observable task management system.*

---

## 📌 Executive Summary

Modern cloud-native systems must handle unexpected traffic spikes, recover gracefully from compute failures, prevent database bottlenecks, and offer continuous observability. **CloudTask** demonstrates how these production resilience patterns operate in practice:

- **Horizontal Scaling**: Multiple Spring Boot application instances (`App-1` on port 8081 and `App-2` on port 8082).
- **Load Balancing**: Nginx reverse proxy distributing HTTP traffic via round-robin with health checks and zero-downtime failover.
- **Database Scalability**: MySQL 8.0 with HikariCP connection pooling, indexed queries, and pagination.
- **Full Observability**: Spring Boot Actuator, Prometheus metrics scraping every 5 seconds, and a live Grafana dashboard.
- **Real Performance Benchmarking**: Apache JMeter load tests under 50 concurrent threads comparing single-instance vs. dual-instance cluster performance.

---

## 🏛️ System Architecture

```
+-------------------------------------------------------------+
|                     Traffic Sources                         |
|   1. End Users (Web Browser)    2. Apache JMeter (50 Users) |
+-------------------------------------------------------------+
                              |
                              v
+-------------------------------------------------------------+
|             Nginx Reverse Proxy & Load Balancer             |
|                 (Port 80 - Round Robin)                     |
+-------------------------------------------------------------+
               /                              \
              v                                v
+-----------------------------+  +-----------------------------+
|    Spring Boot App-1        |  |    Spring Boot App-2        |
|    (Port 8081 / Docker)     |  |    (Port 8082 / Docker)     |
|   - Stateless Signed Auth   |  |   - Stateless Signed Auth   |
|   - Actuator / Prometheus   |  |   - Actuator / Prometheus   |
|   - HikariCP Pool (Max: 10) |  |   - HikariCP Pool (Max: 10) |
+-----------------------------+  +-----------------------------+
               \                              /
                v                            v
+-------------------------------------------------------------+
|                 Persistent MySQL 8.0 Database               |
|      - Port 3306 (host.docker.internal)                     |
|      - B-Tree Composite & Status Indexes                    |
|      - Connection Pool (Min Idle: 5, Max: 10)               |
+-------------------------------------------------------------+

+-------------------------------------------------------------+
|                   Observability Pipeline                    |
|   Prometheus (Port 9090) <---> Grafana Dashboard (Port 3000)|
+-------------------------------------------------------------+
```

---

## 🚀 Quick Start Guide (Local Deployment)

### Prerequisites
- Java JDK 17, 21, or 26
- Docker Desktop (Running)
- MySQL Server 8.0 (Running on port 3306)

### Step 1: Clone & Configure
```powershell
git clone <your-repo-url>
cd CloudTask/Cloud
```

### Step 2: Initialize MySQL Database
```powershell
# Create database and apply optimized schema with indexes:
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS cloudtask_db;"
mysql -u root -p cloudtask_db < src/main/resources/schema.sql
```

### Step 3: Launch Cluster via Docker Compose
```powershell
# Build application jar and start all services (Nginx, App-1, App-2, Prometheus, Grafana)
.\mvnw.cmd package -DskipTests
docker compose up -d --build
```

### Step 4: Access Endpoints
| Component | URL | Credentials / Notes |
| :--- | :--- | :--- |
| **CloudTask Web App (Nginx)** | `http://localhost/` | Load-balanced between App-1 & App-2 |
| **Direct Instance 1** | `http://localhost:8081/` | Served directly by App-1 |
| **Direct Instance 2** | `http://localhost:8082/` | Served directly by App-2 |
| **System Dashboard** | `http://localhost/dashboard` | Live JVM memory, thread count & DB pool stats |
| **Prometheus Telemetry** | `http://localhost:9090/` | Inspect targets & raw metric queries |
| **Grafana Dashboard** | `http://localhost:3000/` | Login: `admin` / `admin` |

---

## 🧪 Real Performance Benchmarking (Apache JMeter)

We performed automated stress testing using **Apache JMeter 5.6.3** with **50 concurrent users** sending **1,000 total requests**:

| Metric | Single Instance (`App-1` Only) | Scaled Cluster (`Nginx` + `App-1` + `App-2`) | Impact |
| :--- | :--- | :--- | :--- |
| **Concurrent Users** | 50 threads | 50 threads | High Concurrency Spike |
| **Total Requests** | 1,000 | 1,000 | 100% completed |
| **Error Rate** | **0.70%** (7 failed connections) | **0.00%** (Zero errors) | **100% Reliability** |
| **Max Response Time**| 855 ms | **520 ms** | **39.2% Latency Reduction** |
| **Average Response Time**| 46 ms | 61 ms (includes proxy hop) | Stable throughout |
| **Fault Recovery During Outage** | 100% Downtime if App stops | **0% Downtime** (routed to healthy node) | **Zero-Downtime High Availability** |

---

## 🛡️ Fault Recovery Demonstration

1. Verify round-robin load balancing:
   ```powershell
   1..4 | ForEach-Object { (Invoke-RestMethod -Uri "http://localhost/api/health").instanceId }
   # Output: App-1, App-2, App-1, App-2
   ```
2. Inject compute failure by stopping `App-1`:
   ```powershell
   docker stop cloudtask-app1
   1..4 | ForEach-Object { (Invoke-RestMethod -Uri "http://localhost/api/health").instanceId }
   # Output: App-2, App-2, App-2, App-2 (0 dropped requests!)
   ```
3. Recover `App-1`:
   ```powershell
   docker start cloudtask-app1
   # App-1 boots, health check passes, and Nginx re-incorporates it into rotation seamlessly!
   ```

---

## 🗄️ Database Scalability Highlights

1. **HikariCP Connection Pool**:
   - `maximum-pool-size=10`: Restricts peak load to prevent database thrashing.
   - `minimum-idle=5`: Warm connections ready to serve immediate traffic.
2. **Strategic B-Tree Indexes**:
   - `idx_tasks_user_id`: Fast lookup of tasks belonging to a user.
   - `idx_tasks_status`: Accelerated filtering for `PENDING`, `IN_PROGRESS`, and `COMPLETED`.
   - `idx_tasks_user_status`: Composite index optimizing user dashboard aggregations.
   - `idx_tasks_created_at`: High-speed reverse chronological pagination.
3. **Database Pagination**:
   - `PageRequest.of(page, size)` prevents unbounded memory consumption when tables contain tens of thousands of tasks.

---

## 👥 Hackathon Team
- **Project**: CloudTask
- **Domain**: Cloud-Native Systems & Distributed Infrastructure
- **Track**: Zero Origin Hackathon — Problem Statement 5

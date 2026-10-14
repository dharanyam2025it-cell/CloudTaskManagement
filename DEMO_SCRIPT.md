# CloudTask — Hackathon Presentation & Live Demo Script

> **Problem Statement 5: Scalable Real-Time Application Infrastructure**  
> **Target Audience**: Hackathon Judges & Evaluators  
> **Duration**: 5 Minutes

---

## 🎤 Part 1: Elevator Pitch & Problem (1 Minute)

> *"Good morning/afternoon, judges! I am a 2nd-year IT student presenting **CloudTask** for Problem Statement 5: Scalable Real-Time Application Infrastructure.*
>
> *Traditional web applications running on a single server face three major catastrophic failure points:*
> 1. *Traffic Spikes cause CPU and memory exhaustion.*
> 2. *Server crashes take down 100% of user traffic.*
> 3. *Database connections are overwhelmed without pooling and indexing.*
>
> *To solve this, we built **CloudTask** — a cloud-native, horizontally scalable task management system equipped with Nginx load balancing, automated fault recovery, MySQL connection pooling, and full Prometheus/Grafana observability."*

---

## 🖥️ Part 2: Live Feature Demonstration (2.5 Minutes)

### Step 1: Open the Application & Prove Load Balancing
1. Open your browser to `http://localhost/`.
2. **Point out the Top Badge**:  
   > *"Notice the badge in our top navigation bar: `Served by: App-1`. When I refresh the page, it instantly alternates to `Served by: App-2`. Nginx is dynamically load-balancing incoming requests between two separate containerized Spring Boot instances."*

### Step 2: User Flow & Task Management
1. Log in or create an account with username `alex` and password `password123`.
2. Create a new task: `Deploy CloudTask Cluster`.
3. Click **"Start"** &rarr; status updates to `In Progress` with a blue badge.
4. Click **"Complete"** &rarr; status updates to `Completed` with a green badge.
   > *"All tasks persist reliably in MySQL 8.0, and our stateless signed authentication tokens ensure users never lose their login session even when shifted between instances."*

### Step 3: Real-Time Telemetry Dashboard
1. Click **"System Dashboard"** in the top navigation bar (`http://localhost/dashboard`).
   > *"This dashboard exposes real-time telemetry from the currently serving instance: JVM heap memory usage, active threads, and our HikariCP connection pool. Notice that HikariCP keeps a minimum of 5 warm connections and caps at 10 to protect MySQL from thrashing under heavy loads."*

### Step 4: The 'Kill Instance' Fault Recovery Demo (Judge Favorite!)
1. Open PowerShell and run:
   ```powershell
   docker stop cloudtask-app1
   ```
2. Switch back to your browser and refresh `http://localhost/tasks`.
   > *"Instance 1 has just crashed. But watch what happens in the browser: zero 502 Bad Gateway errors, zero downtime! The badge seamlessly switches to `Served by: App-2`. Nginx detected the dead instance within milliseconds and automatically re-routed our request."*
3. Restart `App-1`:
   ```powershell
   docker start cloudtask-app1
   ```
   > *"When App-1 recovers, Nginx automatically welcomes it back into the active rotation without restarting any services."*

---

## 📊 Part 3: Monitoring & Load Test Results (1 Minute)

### 1. Show the Grafana Dashboard
1. Open `http://localhost:3000` (Login: `admin` / `admin`).
2. Open the **CloudTask — Cluster Scalability & Performance** dashboard.
   > *"Our cluster exports Micrometer Prometheus metrics scraped every 5 seconds. In Grafana, we can monitor request rates per instance, average response latency, and active database connection saturation."*

### 2. Present Apache JMeter Performance Data
Show the comparison slide or table:
> *"We stress-tested our system using Apache JMeter with 50 concurrent users sending 1,000 requests:*
> - *Under a single instance, connection contention caused a **0.70% error rate** with response times reaching 855 ms.*
> - *Under our scaled Nginx cluster, error rates dropped to **0.00% (zero dropped requests)** and peak response time plummeted by **39.2% down to 520 ms**."*

---

## 🔮 Part 4: Conclusion & Future Scope (30 Seconds)

> *"In summary, CloudTask fulfills all requirements of Problem Statement 5: horizontal scaling, load balancing, health monitoring, fault recovery, and database connection optimization using completely free, accessible tools.*
>
> *For future extensions, we can implement MySQL Read Replicas with ProxySQL for read-heavy database scaling, and deploy using Kubernetes (K8s) Horizontal Pod Autoscalers (HPA).*
>
> *Thank you, judges! I'd be happy to take your questions."*

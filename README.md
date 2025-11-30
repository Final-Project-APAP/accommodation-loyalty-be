# Praktikum 9

## 1. Bukti screenshot deployment
# Test Login BE-1
![Login BE 1](https://i.imgur.com/IBbIPan.png)

# Get All Posts BE-1
![Post BE 1](https://i.imgur.com/vgGJIsE.png)

# Test Login BE-2
![Login BE 2](https://i.imgur.com/aEjmi96.png)

# Get All Profile BE-2
![Login BE 1](https://i.imgur.com/pFw3ElW.png)

# Test BE-1 BE-2
![BE-1 BE-2](https://i.imgur.com/ewDVjTJ.png)

# Test BE-2 BE-1
![BE-1 BE-1](https://i.imgur.com/ijeuLg0.png)

# Test FE Praktikum
![FE Praktikum](https://i.imgur.com/UaVdxt6.png)

# Test BE TI
![BE TI](https://i.imgur.com/p2eCJ7C.png)

# Test FE TI
![FE TI](https://i.imgur.com/Bq15HO7.png)

## 2. Pipeline CI/CD
![Grafik Pipeline CI/CD](https://i.imgur.com/QDJg7Xv.png)

Deskripsi singkat:

- Developer push code ke GitLab
- GitLab Runner otomatis trigger build menggunakan Maven/Gradle
- Hasil build di-containerize menjadi Docker image
- Image di-push ke Docker Hub
- K3s cluster pull image dari Docker Hub
- Deploy aplikasi Spring Boot ke K3s di EC2 instance

## 3. Pipeline CI/CD Improvement

```mermaid
graph TB
    subgraph "CI/CD Pipeline Improved - Production Ready"
        B1[Code] --> B2[Commit]
        B2 --> B3[Push to GitLab]
        B3 --> B4[GitLab Runner Triggered]
        
        B4 --> B5[Run Unit Tests]
        B5 --> B6{Tests Pass?}
        B6 -->|No| B7[Notify Team - Failed]
        B6 -->|Yes| B8[Code Quality Check - SonarQube]
        
        B8 --> B9{Quality Gate Pass?}
        B9 -->|No| B10[Notify Team - Quality Issues]
        B9 -->|Yes| B11[Build dengan Maven/Gradle]
        
        B11 --> B12[Run Integration Tests]
        B12 --> B13{Tests Pass?}
        B13 -->|No| B14[Notify Team - Failed]
        B13 -->|Yes| B15[Create Docker Image]
        
        B15 --> B16[Security Scan - Trivy/Snyk]
        B16 --> B17{Vulnerabilities?}
        B17 -->|Critical| B18[Block & Notify Team]
        B17 -->|Safe| B19[Push to Docker Hub]
        
        B19 --> B20[Deploy to Staging Environment]
        B20 --> B21[Run Smoke Tests]
        B21 --> B22{Tests Pass?}
        B22 -->|No| B23[Rollback Staging]
        B22 -->|Yes| B24[Manual Approval]
        
        B24 --> B25[Deploy to Production K3s]
        B25 --> B26[Health Check]
        B26 --> B27{Healthy?}
        B27 -->|No| B28[Auto Rollback]
        B27 -->|Yes| B29[Application Running]
        B29 --> B30[Send Success Notification]
        
        style B1 fill:#4A90E2,color:#fff
        style B5 fill:#9B59B6,color:#fff
        style B8 fill:#E67E22,color:#fff
        style B11 fill:#34495E,color:#fff
        style B15 fill:#2C3E50,color:#fff
        style B16 fill:#C0392B,color:#fff
        style B19 fill:#2E86DE,color:#fff
        style B20 fill:#16A085,color:#fff
        style B25 fill:#3498DB,color:#fff
        style B26 fill:#F39C12,color:#fff
        style B29 fill:#27AE60,color:#fff
        style B28 fill:#E74C3C,color:#fff
    end
```

Untuk pipeline yang lebih complete dan terstruktur, berikut improvement yang saya lakukan:
Penambahan tahapan:

- Testing Stage: Unit test, integration test sebelum build
- Code Quality Check: SonarQube untuk analisis code quality
- Security Scanning: Scan vulnerabilities di Docker image
- Staging Environment: Deploy ke staging dulu sebelum production
- Health Check: Automated health check setelah deployment
- Rollback Mechanism: Automatic rollback jika deployment gagal
- Notification: Slack/Email notification untuk setiap stage

Penjelasan singkat improvement:
Pipeline improvement menambahkan layer quality assurance, security, dan monitoring yang membuat deployment lebih aman dan reliable. Dengan staging environment, kita bisa test dulu sebelum ke production, dan rollback mechanism memastikan zero-downtime jika ada masalah.

## 4. Mengapa EC2 instance harus dikaitkan dengan Elastic IP? Apa yang terjadi jika tidak dikaitkan?
Alasan mengaitkan Elastic IP:
- Elastic IP memberikan alamat IP publik yang tetap (static) pada instance EC2.
- IP ini tidak berubah meskipun instance stop–start, reboot, atau autoscaling.
- Sangat penting untuk deployment karena:
    - Digunakan sebagai target untuk pull image, akses API, atau endpoint aplikasi.
    - Dibutuhkan untuk DNS mapping (kalau service kamu pakai domain).
    - Memastikan pipeline GitLab, Docker Hub, atau klien lain selalu bisa mengakses server dengan alamat yang sama.

Jika tidak menggunakan Elastic IP:

- EC2 hanya mendapat public IP dinamis.
- IP akan berubah setiap kali instance stop–start.
- Pipeline CI/CD, kubectl, DNS, K3s node address, dll bisa gagal mengakses server.
- Kamu harus update IP secara manual terus-menerus, yang tidak efisien.

## 5. Perbedaan utama penggunaan Docker dan Kubernetes pada praktikum

Docker	
- Menjalankan aplikasi dalam satu container	
- Manual: docker run, docker restart, dll	
- Tidak ada load balancing bawaan	
- Tidak melakukan otomatisasi recovery	
- Cocok untuk development	

Kubernetes
- Mengatur banyak container dalam cluster
- Otomatis: self-healing, scaling, rolling update
- Memiliki Service, Ingress, dan scheduler
- Pod akan otomatis restart bila crash
- Cocok untuk production

Kesimpulan:
Pada praktikum, Docker dipakai untuk build dan menjalankan image aplikasi, sedangkan Kubernetes dipakai untuk deployment tingkat lanjut seperti scheduling, service discovery, dan stable operation.

## 6. Bagian pipeline mana yang paling penting, dan mengapa?
Bagian Build → Push Docker Image → Deploy ke K3s adalah bagian paling penting karena ini adalah titik transisi antara code → artifact → aplikasi berjalan.

Alasan:
- Build memastikan code valid & bisa dikompilasi.
- Docker push memastikan artifact tersimpan secara versi di registry.
- Deploy memastikan aplikasi ter-update otomatis di server tanpa intervensi manual.
- Tanpa tiga tahap ini, CI/CD tidak berarti apa-apa karena aplikasi tidak pernah benar-benar sampai ke server.

## 7. Penjelasan 5 file konfigurasi Kubernetes

3 file dalam folder k8s/
1. deployment.yaml
    - Mengatur Pod template, container image, jumlah replica, command, dan restart policy.
    - File inti untuk menjalankan aplikasi di cluster.
2. service.yaml
    - Expose aplikasi sebagai service internal/eksternal.
    - Pada praktikum menggunakan ClusterIP, artinya service hanya bisa diakses dalam cluster.
3. ingress.yaml (jika digunakan)
    - Mengatur routing HTTP/HTTPS dari luar cluster ke service.
    - Dipakai jika kamu ingin domain ingress.

2 file yang dibuat di .gitlab-ci.yml
1. secret.yaml
    - Menyimpan data sensitif seperti:
        - Credentials database
        - User & password Docker registry
        - API key
    - Disimpan sebagai secret Kubernetes (Opaque) kemudian dipanggil oleh Pod.
2. config.yaml
    - Menyimpan environment non-sensitif seperti:
        - DB_URL
        - App mode (PROD, DEV)
        - Port config
    - Disebut ConfigMap, digunakan untuk konfigurasi aplikasi.

## 8. Bagian mana yang menerapkan “start on restart”? Bagaimana cara kerjanya?
**Docker (database container)**

Di docker-compose.yaml, ada:

```restart: always```

Artinya: Jika server mati → hidup lagi → container otomatis dijalankan ulang.

**Kubernetes**

Di deployment.yaml, bagian ini:
```restartPolicy: Always```

Atau default Deployment memang memakai restart otomatis untuk Pod.
Sehingga:
- Jika node restart → Kubernetes akan memulai ulang Pod.
- Jika Pod crash → Kubernetes otomatis recreate Pod.
Inilah yang membuat service tetap hidup walau server reboot.

## 9. Keuntungan menggunakan Kubernetes dibandingkan hanya menjalankan Docker image
1. Self-healing: Pod restart otomatis jika crash.
2. Scaling mudah: Tinggal ubah replica dari 1 → n.
3. Load balancing otomatis: Dengan Service.
4. Zero-downtime deployment: Rolling update.
5. Declarative configuration: Semua dalam YAML → reproducible.
6. Lebih stabil untuk production.
7. Monitoring & observability lebih baik.
8. Service discovery: ClusterIP memudahkan komunikasi antar-service.

Dengan Docker saja, kamu harus mengelola semua hal tersebut secara manual.

## 10. Perbedaan ClusterIP, NodePort, dan LoadBalancer + alasan memilih ClusterIP

**ClusterIP (default)**
- Hanya bisa diakses dari dalam cluster.
- Dipakai untuk komunikasi antar-service.
- Paling aman dan sederhana.

**NodePort**
- Membuka port pada seluruh node (misal 30080).
- Bisa diakses dari luar cluster via <node-ip>:nodePort.
- Lebih terbuka, tapi tidak recommended untuk production.

**LoadBalancer**
- Membuat load balancer cloud (AWS ELB).
- Akses langsung via endpoint LB.
- Paling modern tetapi berbayar dan overkill untuk praktikum.

**Mengapa praktikum menggunakan ClusterIP?**
- Kalian memakai K3s single node.
- Aplikasi diakses dari localhost EC2 saja, tidak butuh load balancer.
- Aman dan sederhana.
- Menghindari biaya AWS (ELB).

## 11. Pelajaran terpenting dari deployment otomatis dan penerapan CI/CD ke proyek lain

**Pelajaran penting:**
- Deployment tidak lagi manual → otomatis, cepat, dan minim error.
- Pipeline membantu mendeteksi error lebih awal.
- Infrastruktur menjadi reproducible dan mudah dipindahkan.
- Mengerti pentingnya containerization dan orkestrasi.

**Cara menerapkan CI/CD di proyek lain:**
- Set pipeline untuk:
    - Build aplikasi
    - Testing unit/integration
    - Build & push Docker image
    - Deploy otomatis (SSH, Kubernetes, Vercel, Cloud Run, dsb.)
- Gunakan Git sebagai satu-satunya sumber kebenaran (single source of truth).
- Semua perubahan code → trigger pipeline → aplikasi selalu up-to-date.


## Dokumentasi API
Untuk melihat dokumentasi api, silahkan jalankan backend spring boot ini lalu buka ```http://localhost:8080/swagger-ui/index.html``` pada browser (port menyesuaikan),
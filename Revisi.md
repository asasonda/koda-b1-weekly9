# Revisi Weekly9

## List Revisi yang dikerjakan

Melakukan perbaikan dan tambahan dari kekurangan yang terdapat pada weekly 9, didamana perbaikan ini dikerjakan sesuai dengan technical feedback yang diberikan.

List perbaikan & kekurangan:

- (Pagination) Memperbaiki pagination saat size=100 agar sesuai dengan batas repository.
- (MDC) Memperbaiki restoration MDC agar mengembalikan previousValue, bukan correlation ID baru.
- Ambiguous Bean Injection.
- Pemisahan aturan validasi input dari aturan bisnis.
- Implementasikan Searching, Filtering, Sorting, dan Pagination pada data Ticket. filtering berdasarkan Category, Priority, dan Status.
- Pelengkapan cakupan unit test untuk Services dan MockMvc agar seluruh pengujian berjalan lancar dan konsisten.

---

## 1. (Pagination) Memperbaiki pagination saat size=100 agar sesuai dengan batas repository dan untuk mengecek apakah masih ada data berikutnya

**File:** /repositories/InMemoryTicketRepository.java

### hasil perubahan

```java
@Override
public List<Category> findAfter(long afterId, int limit) {
    if(afterId < 0 || limit < 1 || limit > 101){
        throw new InvalidRequestException("Invalid Pagination Parameter");
    }
    return categories.tailMap(afterId, false)
                        .values()
                        .stream()
                        .limit(limit)
                        .toList();
}
```

---

**File:** /repositories/InMemoryCategoryRepository.java

### Hasil perubahan

```java
@Override
public List<Category> findAfter(long afterId, int limit) {
    if(afterId < 0 || limit < 1 || limit > 101){
        throw new InvalidRequestException("Invalid Pagination Parameter");
    }
    return categories.tailMap(afterId, false)
                        .values()
                        .stream()
                        .limit(limit)
                        .toList();
}
```

## 2. (MDC) Memperbaiki restoration MDC agar mengembalikan previousValue, bukan correlation ID baru.

```java
@Override
protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain)
        throws ServletException, IOException
{
    String correlationId = UUID.randomUUID().toString();
    String previousValue = MDC.get(MDC_KEY);
    response.setHeader(HEADER_NAME, correlationId);
    MDC.put(MDC_KEY, correlationId);
    try {
        filterChain.doFilter(request, response);
    } finally {
        if (previousValue == null) {
            MDC.remove(MDC_KEY);
        } else {
            MDC.put(MDC_KEY, previousValue);
        }
    }
}
```

Permasalahan pada implementasi sebelumnya adalah saya menggunakan correlationId ketika melakukan restoration, padahal seharusnya menggunakan previousValue.

sebelumnya:

```java
MDC.put(MDC_KEY, correlationId);
```

Hal ini menyebabkan nilai MDC sebelumnya tidak dikembalikan dan correlation ID yang baru tetap tersimpan pada thread. Kondisi ini berpotensi menyebabkan context logging yang tidak sesuai ketika thread digunakan kembali untuk memproses request lain.

Oleh karena itu, perbaikannya adalah menggunakan previousValue pada proses restoration dan memastikan proses cleanup tetap dijalankan melalui blok finally, baik ketika request berhasil maupun ketika terjadi exception.

## 3. Ambiguous Bean Injection.

Setelah pemeriksaan terhadap konfigurasi bean dan dependency injection serta koda yang saya miliki, tidak ditemukan konflik pemilihan bean pada dependency yang digunakan. Beberapa bean dengan tipe ApplicationRunner digunakan untuk kebutuhan startup yang berbeda dan tidak menyebabkan ambiguous injection.

## 4. Pemisahan aturan validasi input dari aturan bisnis.

SUDAH SESUAI: Validasi input di DTO dan @Valid Controller dengan bisnis rule nya di servise.

Pada project saya, validasi input dilakukan menggunakan Jakarta Bean Validation pada DTO dan dipicu melalui @Valid di Controller. Sementara itu, aturan bisnis seperti pengecekan duplicate report number, penentuan status awal ticket, serta pemeriksaan keberadaan ticket diletakkan di Service. Dengan pemisahan tersebut, Controller bertanggung jawab terhadap validasi request, sedangkan Service bertanggung jawab terhadap aturan dan proses bisnis aplikasi.

## 5. Implementasikan Searching, Filtering, Sorting, dan Pagination pada data Ticket. filtering berdasarkan Category, Priority, dan Status.

```java
### searching, filter, pagination
GET {{base}}/api/v1/ticket/search?keyword=upload&category=Bug&priority=HIGH&status=OPEN&sortBy=createdAt&direction=DESC&page=0&size=10
Accept: application/json
```

response:

```java
HTTP/1.1 200
X-Correlation-ID: ba021158-ac0d-413c-8c69-d536b202114e
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Referrer-Policy: strict-origin-when-cross-origin
Vary: Origin, Access-Control-Request-Method, Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 01 Jan 2027 10:46:28 GMT
Connection: close

{
  "items": [
    {
      "id": 1,
      "reportNumber": "TKT-2026-0001",
      "title": "Aplikasi sering Error saat upload gambar",
      "description": "Pada saat upload gambar > 2mb, aplikasi sering close otomatis",
      "category": "Bug",
      "priority": "HIGH",
      "status": "OPEN",
      "createdAt": "2026-12-07T22:15:00+07:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "page": 0,
  "size": 10
}
```

---

## 6. Pelengkapan cakupan unit test untuk Services dan MockMvc agar seluruh pengujian berjalan lancar dan konsisten.

sebelumnya udh ada unit testing ticket lengkap dengan repository, service, dan controller.

kekurangan: namun belum ada unit testing untuk category

**File:** test/category/repository/InMemoryCategoryRepositoryTest.java

![Category](screenshot/repoCategoryTest.png)

**File:** test/category/service/CategoryServiceTest.java

![Category](screenshot/serviceCategoryTest.png)

**File:** test/category/controller/CategoryControllerTest.java

![Category](screenshot/controllerCategoryTest.png)

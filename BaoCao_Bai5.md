# Báo Cáo Bài 5: Hệ thống Quản lý Tour Du lịch (Travel Booking)

## 1. Thiết kế Kiến trúc & Logic

### Danh sách Công cụ và Annotation sử dụng

| Quy tắc nghiệp vụ | Công cụ / Annotation | Loại Validation | Lý do sử dụng |
| :--- | :--- | :--- | :--- |
| **Mã Tour** (Bắt buộc, VN_ hoặc INT_ + 5 số) | `@NotNull`, `@ValidTourCode` | Standard & Custom Field-level | `@NotNull` đảm bảo không bị rỗng. `@ValidTourCode` là Custom Annotation cấp trường (Field-level) kiểm tra định dạng chính xác bằng Regex `^(VN\|INT)_\d{5}$` thay vì dùng `@Pattern` thông thường để code rõ ràng, dễ bảo trì và tái sử dụng. |
| **Giá người lớn** (> 0) | `@NotNull`, `@Positive` | Standard | Đây là điều kiện cơ bản đối với một trường số độc lập nên sử dụng annotation chuẩn là tối ưu nhất. |
| **Giá trẻ em** (> 0) | `@NotNull`, `@Positive` | Standard | Tương tự như giá người lớn, dùng annotation chuẩn. |
| **Giá trẻ em $\le$ Giá người lớn** | `@ValidTourPrice` | Custom Class-level | Cần so sánh 2 trường `childPrice` và `adultPrice` với nhau. Do Validation chuẩn không hỗ trợ cross-field validation trực tiếp, việc tạo một Annotation cấp Class cho `TourDto` là bắt buộc. Khi có lỗi, lỗi được gán ngược lại cho trường `childPrice` bằng `ConstraintValidatorContext`. |
| **Ngày khởi hành** ($\ge$ Hôm nay) | `@NotNull`, `@FutureOrPresent` | Standard | Spring/Hibernate Validator đã hỗ trợ sẵn việc so sánh thời gian hiện tại rất chuẩn xác. |
| **Ngày kết thúc** (> Ngày khởi hành) | `@ValidTourSchedule` | Custom Class-level | Đây là logic kinh điển của cross-field validation. Bắt buộc phải dùng Custom Class-level Annotation. Lỗi sẽ được gán trực tiếp cho trường `endDate` khi `endDate` nhỏ hơn hoặc bằng `startDate`. |

### Luồng Dữ liệu (Data Flow)

```mermaid
sequenceDiagram
    participant U as User (Trình duyệt)
    participant C as TourController
    participant V as Hibernate Validator
    participant T as Thymeleaf View

    U->>C: POST /tours/create (Dữ liệu form)
    Note over C: @Valid @ModelAttribute("tour")
    C->>V: Yêu cầu xác thực TourDto
    V->>V: Kiểm tra Standard Annotations (@NotNull, @Positive, @FutureOrPresent)
    V->>V: Kiểm tra Custom Field-level (@ValidTourCode)
    V->>V: Kiểm tra Custom Class-level (@ValidTourSchedule, @ValidTourPrice)
    V-->>C: Trả về BindingResult (Chứa danh sách lỗi nếu có)
    
    alt Nếu BindingResult có lỗi (Validation Fail)
        C-->>T: Trả về view "create-tour" kèm model "tour" (giữ lại dữ liệu cũ) và BindingResult
        T-->>U: Hiển thị lại form HTML, kèm các dòng chữ đỏ dưới ô nhập sai (th:errors)
    else Nếu Dữ liệu hợp lệ
        C->>C: Xử lý lưu dữ liệu (Database/Service...)
        C-->>T: Trả về view "create-tour" kèm thông báo thành công
        T-->>U: Hiển thị thông báo "Tạo Tour thành công!"
    end
```

---

## 2. Kịch bản Test rủi ro (Test Cases độc hại)

Hệ thống đã được thiết kế để chống chịu các bộ dữ liệu bất thường và ngăn chặn lỗi 500 (Internal Server Error) thông qua cơ chế kiểm tra Null-Safety trong các hàm `isValid()`. Dưới đây là 3 kịch bản:

### Kịch bản 1: Bỏ trống các trường yêu cầu logic Class-Level (Nhập ngày bắt đầu, bỏ trống ngày kết thúc)
- **Dữ liệu gửi lên**: `startDate = 2025-01-01`, `endDate = null`
- **Hành vi hệ thống**: Thay vì để `TourScheduleValidator` cố gắng gọi `endDate.isAfter(startDate)` và văng lỗi **NullPointerException (500)**, bên trong `isValid` đã cài đặt:
  ```java
  if (tourDto.getStartDate() == null || tourDto.getEndDate() == null) return true;
  ```
- **Kết quả trả về**: Validator class-level sẽ trả về `true` (bỏ qua), và nhường việc báo lỗi lại cho annotation `@NotNull` của trường `endDate`. Hệ thống an toàn trả về 400 Bad Request kèm thông báo "Ngày kết thúc không được để trống" lên UI.

### Kịch bản 2: Giá trị số âm và vi phạm logic Cross-Field cùng lúc
- **Dữ liệu gửi lên**: `adultPrice = -500`, `childPrice = -1000`
- **Hành vi hệ thống**: Các annotation chuẩn `@Positive` sẽ bắt lỗi các số âm. Song song đó, `TourPriceValidator` (Class-level) vẫn hoạt động và phát hiện `-1000 <= -500`. Do không xảy ra exception toán học nào cả, bộ validator hoạt động độc lập và song song.
- **Kết quả trả về**: Form hiển thị 2 lỗi đồng thời dưới cả hai trường Giá tiền là "Giá phải lớn hơn 0" thay vì Crash.

### Kịch bản 3: Mã Tour chứa các mã nhúng Script (XSS Attempt)
- **Dữ liệu gửi lên**: `tourCode = <script>alert(1)</script>`
- **Hành vi hệ thống**: `TourCodeValidator` sử dụng chuỗi Regex chặt chẽ `^(VN|INT)_\d{5}$` (nghĩa là chuỗi phải bắt đầu ở ký tự đầu tiên và kết thúc tại đúng số cuối cùng, không cho phép ký tự lạ thừa thãi). Việc kiểm tra bằng `matches()` giúp từ chối hoàn toàn chuỗi có chứa `<script>`.
- **Kết quả trả về**: Hệ thống chặn lại từ vòng Validation và hiển thị lỗi Thymeleaf "Mã Tour không hợp lệ". Dữ liệu không bao giờ lọt được xuống tầng View/Database và không bị thực thi mã JavaScript độc hại. Hơn nữa, Thymeleaf sử dụng `th:field` và `th:text` mặc định sẽ escape HTML (Mã hóa thực thể HTML), chống XSS tuyệt đối ngay cả khi cố tình in ra.

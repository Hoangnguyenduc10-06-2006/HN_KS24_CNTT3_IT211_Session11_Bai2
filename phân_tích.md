
Phương thức updateStock hiện tại chứa 03 lỗi logic chính khiến số lượng tồn kho bị sai lệch và vi phạm quy tắc nghiệp vụ:

1. Quên lưu thay đổi vào cơ sở dữ liệu (Database)
   Vấn đề: Sau khi tính toán newStock và gọi product.setStockQuantity(newStock);, trạng thái mới của sản phẩm chỉ mới thay đổi trên bộ nhớ tạm (RAM). Phương thức productRepository.save(product); đã bị bỏ quên.

Hậu quả: Mọi thay đổi về tồn kho (xuất/nhập) đều biến mất ngay sau khi hàm kết thúc, dữ liệu trong database không hề được cập nhật.

2. Sai loại Exception khi xử lý lỗi nghiệp vụ
   Vấn đề: Quy tắc nghiệp vụ quy định không cho phép số lượng tồn kho xuống dưới 0 (lỗi tham số đầu vào quantityChange không hợp lệ so với lượng tồn hiện tại). Tuy nhiên, đoạn code lại ném ra IllegalStateException.

Hậu quả: IllegalStateException thường dùng để chỉ trạng thái hệ thống không hợp lệ (ví dụ: kết nối chưa mở). Đối với lỗi dữ liệu đầu vào vi phạm nghiệp vụ, việc ném ra IllegalArgumentException sẽ chuẩn xác hơn để các tầng phía trên (như Controller) dễ dàng bắt lỗi và trả về HTTP Status phù báo lỗi phù hợp cho client.

3. Thiếu cơ chế ngăn chặn lưu dữ liệu lỗi hoặc thiếu kiểm tra gọi Mock ở kịch bản thất bại
   Vấn đề: Khi xảy ra các trường hợp lỗi như sản phẩm không tồn tại hoặc lỗi âm kho, luồng xử lý cần phải dừng lại lập tức và tuyệt đối không được phép tương tác với hàm save() của Repository. Việc sửa đổi code cần đảm bảo tính chặt chẽ này.














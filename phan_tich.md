Lỗi 1: Tính phí cân nặng với số lẻ (Ví dụ: 1.5kg)
Quy tắc nghiệp vụ: Mỗi kg tiếp theo (hoặc phân số của kg) tính thêm 10.000 VND. Nghĩa là 
phần dư ra dù nhỏ hơn 1kg vẫn phải làm tròn lên thành 1kg để tính tiền 
(Ví dụ: 1.5kg tức là có 0.5kg dư -> phải tính là 1kg tiếp theo -> Phí đúng: $50.000 + 1 \times 10.000 = 60.000$ VND).

Lỗi trong code: Code đang dùng Math.floor(weightKg - 1). Hàm Math.floor() là làm tròn xuống.
Với $1.5\text{kg}$: Math.floor(1.5 - 1) = Math.floor(0.5) = 0.0.Phí cân nặng bị tính thành: 
$50.000 + 0 = 50.000$ VND (Mất tiền của công ty).

Giải pháp: Thay Math.floor() bằng Math.ceil() (Làm tròn lên).


Lỗi 2: Tính phí khoảng cách ở các ngưỡng biên (Ví dụ: 10km, 49km, 50km)
    Quy tắc nghiệp vụ: * Dưới 10km: thêm 0 VND.Từ 10km đến dưới 50km: tính thêm 5.000 VND/km 
(49km thuộc khoảng này).Từ 50km trở lên: tính thêm 4.000 VND/km.Lỗi trong code: * Tại 49km: 
Code chạy vào nhánh else if (distanceKm < 50), tính 49 * 5000 = 245.000 VND. Tuy nhiên, 
quy tắc nghiệp vụ thường ngụ ý tính phí cho số km vượt ngưỡng hoặc tính toàn bộ. Ở đây code đang tính 
lũy tiến nhân trực tiếp. Nếu nhân trực tiếp: tại 49km phí là 245.000 VND, nhưng tại 50km chạy vào nhánh 
else tính 50 * 4000 = 200.000 VND. Vô lý ở chỗ: Đi xa hơn (50km) lại rẻ hơn đi gần (49km)!
    Mặc dù code chạy đúng theo phân nhánh toán học < 50, nhưng về mặt logic nghiệp vụ vận chuyển,
việc nhảy vọt biên thu nhập này là một bug thiết kế logic. 
Biên distanceKm < 50 cần kiểm tra lại cách tính lũy tiến hoặc áp dụng chính xác mốc đồng giá.
---
title: "Đạo hàm & Tích phân: Cuộc chiến Newton vs. Leibniz (Calculus)"
subtitle: "Hai thiên tài, một dịch hạch ở Cambridge, và cuộc tranh luận nảy lửa nhất lịch sử khoa học về toán học của sự chuyển động"
description: "Câu chuyện Isaac Newton và Gottfried Wilhelm Leibniz độc lập phát minh ra giải tích vi tích phân — công cụ mô tả tốc độ thay đổi tức thời và diện tích tích lũy."
level: "thpt"
era: "1665 – 1687"
mathematician: "Isaac Newton & Gottfried Wilhelm Leibniz"
categoryId: "math-thpt-calculus-prob"
difficulty: 2
sortOrder: 2
tags:
  - "đạo hàm"
  - "tích phân"
  - "giải tích"
  - "Isaac Newton"
  - "Gottfried Leibniz"
  - "định lý cơ bản của giải tích"
---

:::story Hai mùa thu cách mạng và cuộc chiến vương quyền toán học
Mùa hè năm 1665, Đại dịch hạch London bùng phát dữ dội, buộc Đại học Cambridge phải đóng cửa. Chàng sinh viên 22 tuổi **Isaac Newton** trở về trang trại quê nhà ở Woolsthorpe trong gần hai năm cách ly — giai đoạn sau này được gọi là *Annus Mirabilis* (Năm kỳ diệu). Ngồi dưới vườn táo, Newton không chỉ suy ngẫm về lực hấp dẫn giữ Mặt Trăng quay quanh Trái Đất, mà còn vấp phải một rào cản toán học: hình học cổ điển của Euclid chỉ đo được những vật đứng yên hoặc chuyển động thẳng đều, còn vận tốc của quả táo rơi hay hành tinh trên quỹ đạo elip thì thay đổi từng khoảnh khắc! Để giải quyết, Newton sáng chế ra "phương pháp thông lượng" (*method of fluxions*) — tức **giải tích** (Calculus).

Nhưng Newton vốn kín tiếng và giữ bản thảo trong ngăn kéo suốt hàng chục năm. Trong khi đó, tại Paris và Hanover từ năm 1673–1676, nhà triết học kiêm toán học Đức **Gottfried Wilhelm Leibniz** tự mình phát minh ra cùng một bộ máy toán học nhưng với hệ ký hiệu xuất sắc hơn hẳn: dấu $dx, dy$ và dấu tích phân $\int$ uốn lượn như chữ S. Khi Leibniz công bố công trình trên tạp chí *Acta Eruditorum* năm 1684, những người ủng hộ Newton cáo buộc Leibniz đạo văn. Cuộc tranh chấp cay đắng kéo dài suốt nhiều thập kỷ, chia rẽ giới toán học Anh và châu Âu lục địa suốt hơn một thế kỷ — dù sử học hiện đại khẳng định cả hai đều là những người phát minh độc lập vĩ đại.
:::

:::mathematician Isaac Newton & Gottfried Wilhelm Leibniz | 1642–1727 (Anh) • 1646–1716 (Đức)
**Sir Isaac Newton** là nhà vật lý và toán học vĩ đại nhất thời Cách mạng Khoa học; ông thống nhất cơ học thiên thể và mặt đất trong bộ *Principia* (1687), phát minh kính viễn vọng phản xạ và đồng sáng lập giải tích. **Gottfried Wilhelm Leibniz** là nhà bác học toàn tài của nước Đức — vừa đồng sáng lập giải tích, vừa phát minh máy tính cơ học bốn phép tính và hệ nhị phân ($0$ và $1$) làm nền tảng cho mọi máy tính hiện đại.
:::

:::timeline Dòng thời gian lịch sử
- **1665–1666** — Trong thời gian tránh dịch hạch tại Woolsthorpe, Newton phát minh phương pháp thông lượng (đạo hàm) và thông lượng ngược (tích phân) để mô tả chuyển động.
- **1669** — Newton viết bản thảo *De analysi per aequationes numero terminorum infinitas* lưu hành trong nhóm hẹp các học giả Anh nhưng chưa xuất bản rộng rãi.
- **1675** — Leibniz tại Paris viết ra ký hiệu tích phân $\int y\,dy = \frac{y^2}{2}$ và đặt nền móng cho phép tính vi phân với cặp ký hiệu $dx, dy$.
- **1684–1686** — Leibniz công bố hai bài báo lịch sử trên *Acta Eruditorum*, chính thức giới thiệu phép tính vi phân (*Nova Methodus*, 1684) và tích phân (1686) tới toàn châu Âu.
- **1687** — Newton xuất bản *Philosophiæ Naturalis Principia Mathematica*, đặt nền móng cho vật lý cổ điển và lần đầu hé lộ các ý tưởng giải tích ra công chúng.
- **1712** — Hội Hoàng gia London (lúc này do Newton làm chủ tịch) công bố báo cáo *Commercium Epistolicum* thiên vị Newton, đẩy cuộc chiến quyền tác giả lên đỉnh điểm.
:::

## Hiểu bản chất thật đơn giản

Trước thế kỷ XVII, toán học giống như một **bức ảnh chụp tĩnh**: bạn có thể đo diện tích hình chữ nhật, độ dốc của một đường thẳng cố định hay vận tốc trung bình của một chiếc xe chạy $100\text{ km}$ trong $2$ giờ. Nhưng ngay khi bạn nhìn vào đồng hồ công-tơ-mét trên xe máy tại *một tích tắc cụ thể*, chiếc kim đang chỉ $47\text{ km/h}$ dù tại đúng tích tắc đó thời gian trôi qua bằng $0$ và quãng đường đi thêm cũng bằng $0$! Làm sao chia $0$ cho $0$ để ra được con số $47$?

:::visual secant-to-tangent-ftc | Từ cát tuyến đến tiếp tuyến và Định lý Cơ bản
Chuyển giữa hai tab, kéo $h \to 0$ để cát tuyến thành tiếp tuyến, rồi quét diện tích để thấy $A'(x)=f(x)$.
:::

Giải tích giải quyết nghịch lý này bằng hai ý tưởng đối xứng như hai mặt của một đồng xu:
1. **Đạo hàm (Derivative) — Phóng đại vô cực:** Nếu bạn phóng to một đường cong bất kỳ dưới kính hiển vi có độ phóng đại càng lúc càng lớn, đoạn cong cực nhỏ đó sẽ duỗi thẳng dần thành một đoạn thẳng! Đạo hàm tại điểm $x$ chính là **độ dốc (hệ số góc) của tiếp tuyến** tại điểm đó — đo **tốc độ thay đổi tức thời**. Trên xe máy, đạo hàm của quãng đường theo thời gian chính là số chỉ trên công-tơ-mét.
2. **Tích phân (Integral) — Ghép mảnh vô hạn:** Ngược lại, nếu bạn chỉ biết vận tốc thay đổi liên tục trên công-tơ-mét ở mỗi giây, làm sao biết tổng quãng đường xe đã đi? Hãy chia khoảng thời gian thành hàng triệu lát cắt siêu mỏng rộng $dt$. Trong mỗi lát cắt bé xíu ấy, vận tốc gần như không đổi, nên quãng đường đi được là diện tích một hình chữ nhật siêu mảnh $v(t) \cdot dt$. Cộng tất cả các mảnh chữ nhật mảnh mai ấy lại (ký hiệu $\int$ là chữ S cách điệu của *Summa* — tổng), bạn thu được **tổng diện tích tích lũy**.

Phép màu vĩ đại nhất của Newton và Leibniz là nhận ra hai bài toán tưởng chừng tách biệt — **tìm độ dốc tiếp tuyến** và **tính diện tích dưới đường cong** — thực chất là **hai phép toán ngược nhau** (như phép nhân và phép chia).

:::theorem Định nghĩa Đạo hàm, Tích phân & Định lý Cơ bản của Giải tích
**Đạo hàm** của hàm số $f(x)$ tại $x$ là giới hạn của tỉ số biến thiên khi khoảng bước $h$ tiến dần về $0$:

$$
f'(x) = \frac{df}{dx} = \lim_{h \to 0} \frac{f(x + h) - f(x)}{h}
$$

**Tích phân xác định** của hàm số liên tục $f(x)$ trên đoạn $[a, b]$ là giới hạn tổng diện tích các dải chữ nhật có chiều rộng $\Delta x_k \to 0$:

$$
\int_a^b f(x)\,dx = \lim_{n \to \infty} \sum_{k=1}^{n} f(x_k^*) \Delta x_k
$$

**Định lý Cơ bản của Giải tích** (Fundamental Theorem of Calculus) nối liền hai khái niệm trên: nếu $F(x)$ là một nguyên hàm của $f(x)$ (tức là $F'(x) = f(x)$), thì tích phân xác định chỉ bằng hiệu giá trị tại hai đầu mút:

$$
\int_a^b f(x)\,dx = F(b) - F(a)
$$
:::

:::example Ví dụ từng bước: Vận tốc rơi của quả táo & Diện tích dưới đường parabol
**Phần 1: Tìm vận tốc tức thời bằng đạo hàm.**
Một quả táo rơi tự do có quãng đường tính theo mét sau $t$ giây gần đúng là $s(t) = 5t^2$. Hỏi tại đúng thời điểm $t = 3$ giây, vận tốc tức thời của quả táo là bao nhiêu?

1. **Lập tỉ số biến thiên trong khoảng thời gian ngắn $h$:**
   $$\frac{s(t + h) - s(t)}{h} = \frac{5(t + h)^2 - 5t^2}{h} = \frac{5(t^2 + 2th + h^2) - 5t^2}{h}$$
2. **Rút gọn các số hạng:**
   $$\frac{10th + 5h^2}{h} = 10t + 5h \quad (h \neq 0)$$
3. **Cho $h \to 0$ để thu lấy giới hạn tức thời:**
   $$v(t) = s'(t) = \lim_{h \to 0} (10t + 5h) = 10t$$
4. **Thay $t = 3$ giây:**
   $$v(3) = 10 \cdot 3 = 30\text{ m/s}$$

**Phần 2: Tính ngược lại quãng đường bằng tích phân.**
Từ hàm vận tốc $v(t) = 10t$, muốn biết quả táo rơi được bao nhiêu mét từ giây $t = 0$ đến $t = 3$, ta dùng nguyên hàm $F(t) = 5t^2$ (vì $F'(t) = 10t$):
$$\int_0^3 10t\,dt = F(3) - F(0) = 5(3^2) - 5(0^2) = 45\text{ m}$$
Đạo hàm biến $5t^2$ thành $10t$, còn tích phân trả $10t$ về đúng $45\text{ m}$ quãng đường rơi!
:::

:::diagram ex-calculus-apple | Táo rơi: vận tốc 30 m/s và quãng đường 45 m
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Không có quá lời khi nói thế giới công nghệ hiện đại được xây trên nền tảng giải tích của Newton và Leibniz:
- **Trí tuệ nhân tạo & Học sâu (Deep Learning):** Quá trình huấn luyện mạng nơ-ron (như ChatGPT hay nhận diện hình ảnh) thực chất là chạy thuật toán *Gradient Descent* — tính đạo hàm riêng của hàm mất mát để dò đường xuống thung lũng sai số nhỏ nhất.
- **Kỹ thuật hàng không & Vũ trụ:** Từ tính toán quỹ đạo tàu Apollo lên Mặt Trăng tới điều khiển tên lửa tái sử dụng của SpaceX, mọi phương trình chuyển động đều là phương trình vi phân.
- **Kinh tế học & Tài chính:** Định giá quyền chọn (Black–Scholes), tối ưu hóa lợi nhuận cận biên và dự báo lạm phát đều dựa trên tốc độ biến thiên và diện tích tích lũy.

Để nối dài bức tranh giải tích sang các lĩnh vực liên quan:
- Xem vai trò của đạo hàm hàm mũ và hàm ngược $\ln(x)$ trong [Logarit — Phát minh kéo dài tuổi thọ nhà thiên văn](/math/thpt/logarithms-and-napier).
- Khám phá tốc độ biến thiên của dao động tuần hoàn $\sin$ và $\cos$ tại [Lượng giác: Từ bản đồ bầu trời đến sóng âm](/math/thpt/trigonometry-and-astronomy).
- Tìm hiểu cách tích phân tính xác suất dưới đường cong hình chuông tại [Định lý Giới hạn Trung tâm & Phân phối Chuẩn](/math/university/central-limit-theorem-and-normal-distribution).
- Xem tích phân kết hợp với sóng lượng giác để phân tách mọi tín hiệu tại [Phân tích Fourier](/math/university/fourier-analysis).

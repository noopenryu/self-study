---
title: "Phương trình Vi phân: Ngôn ngữ mô hình hóa tự nhiên (Differential Equations)"
subtitle: "Khi ẩn số cần tìm không còn là một con số tĩnh lặng như x = 5, mà là cả một quỹ đạo biến thiên theo thời gian"
description: "Làm quen với phương trình vi phân thường (ODE), cách giải phương trình tách biến, mô hình tăng trưởng mũ, Định luật nguội của Newton và dao động điều hòa."
level: "university"
era: "1676 – 1768"
mathematician: "Isaac Newton, Anh em nhà Bernoulli & Leonhard Euler"
categoryId: "math-uni-calculus"
difficulty: 3
sortOrder: 3
tags:
  - "phương trình vi phân"
  - "ODE"
  - "định luật nguội Newton"
  - "tăng trưởng mũ"
  - "dao động điều hòa"
  - "mô hình hóa"
---

:::story Thách thức mật mã năm 1676 của Isaac Newton
Trong một bức thư gửi cho Leibniz năm 1676 (*Epistola Posterior*), Isaac Newton giấu phát hiện quan trọng nhất của mình dưới một chuỗi ký tự đảo lộn (*anagram*) bí ẩn để giữ bản quyền ưu tiên. Khi giải mã ra tiếng Latin, câu văn đó có nghĩa là: **"Thật hữu ích khi giải các phương trình vi phân!"** — bởi vì thiên nhiên hiếm khi nói cho chúng ta biết trực tiếp công thức của một hiện tượng; thiên nhiên chỉ cho biết **quy luật thay đổi** của nó!

Chẳng hạn, không có chiếc đồng hồ nào khắc sẵn công thức nhiệt độ của ly cà phê nóng đặt trên bàn; thứ tự nhiên quy định chỉ là: *cà phê càng nóng hơn phòng bao nhiêu, nó nguội đi nhanh bấy nhiêu*. Thế kỷ XVII–XVIII, Newton cùng **anh em nhà Bernoulli (Jacob và Johann)** và **Leonhard Euler** đã biến việc giải ngược từ "quy luật tốc độ biến thiên" ra "hàm số diễn biến theo thời gian" — gọi là **Phương trình Vi phân (Ordinary Differential Equations – ODE)** — thành ngôn ngữ tối thượng của vật lý, sinh học và kỹ thuật.
:::

:::mathematician Isaac Newton, Anh em nhà Bernoulli & Leonhard Euler | 1642–1727 • 1655–1748 • 1707–1783
**Isaac Newton** viết ra phương trình vi phân đầu tiên để giải chuyển động hành tinh và sự nguội lạnh của vật thể. Hai anh em người Thụy Sĩ **Jacob và Johann Bernoulli** (cũng là thầy của Euler) sáng tạo ra kỹ thuật giải phương trình vi phân tách biến và bài toán đường đoản thời (*brachistochrone*). **Leonhard Euler** hệ thống hóa lời giải phương trình vi phân tuyến tính cấp cao và sáng chế phương pháp số Euler cho các phương trình không giải được bằng tay.
:::

:::timeline Dòng thời gian lịch sử
- **1676** — Newton nêu tầm quan trọng của việc giải phương trình chứa thông lượng (phương trình vi phân) trong thư gửi Leibniz.
- **1690–1696** — Jacob và Johann Bernoulli phát triển kỹ thuật **tách biến** để giải các phương trình vi phân đầu tiên như bài toán dây xích và đường trượt nhanh nhất.
- **1701** — Newton công bố quy luật truyền nhiệt, ngày nay gọi là **Định luật nguội Newton**.
- **1743–1768** — Leonhard Euler giải hoàn chỉnh phương trình vi phân tuyến tính hệ số hằng (như dao động điều hòa) và phát minh phương pháp xấp xỉ số Euler.
:::

## Hiểu bản chất thật đơn giản

Hãy so sánh hai cấp độ tư duy toán học:
- **Trong Đại số:** Bạn giải một phương trình như $2x + 3 = 11$ để tìm ra **một con số tĩnh** ($x = 4$).
- **Trong Phương trình Vi phân (ODE):** Bạn giải một phương trình chứa cả hàm số $y(t)$ lẫn tốc độ thay đổi $y'(t)$ (hoặc gia tốc $y''(t)$) để tìm ra **cả một bộ phim — một hàm số hoàn chỉnh $y(t)$** mô tả quá khứ, hiện tại và tương lai!

Có 4 quy luật kinh điển xuất hiện ở khắp mọi nơi trong đời sống:
1. **Tăng trưởng / Phân rã mũ ($y' = k y$):** Tốc độ thay đổi tỉ lệ thuận với lượng hiện có. Tiền gửi ngân hàng lãi kép liên tục tăng nhanh dần vì tiền lãi sinh ra thêm lãi; chất phóng xạ phân rã chậm dần vì lượng nguyên tử còn lại ít đi.
2. **Định luật nguội Newton ($T' = -k(T - T_{\text{env}})$):** Ly cà phê ở $90^\circ\text{C}$ trong phòng $25^\circ\text{C}$ sẽ nguội rất nhanh lúc mới pha (chênh lệch nhiệt lớn $65^\circ\text{C}$), rồi nguội chậm dần và tiến sát chứ không thấp hơn nhiệt độ phòng $25^\circ\text{C}$.
3. **Tăng trưởng Logistic:** Trong môi trường tài nguyên hữu hạn, quần thể vi khuẩn hay dịch bệnh ban đầu tăng theo hàm mũ, nhưng khi chạm gần sức chứa tối đa của môi trường thì chậm lại thành hình chữ S.
4. **Dao động điều hòa ($y'' + \omega^2 y = 0$):** Lò xo hay con lắc kéo lệch khỏi tâm một đoạn $y$ sẽ chịu lực kéo ngược về tâm tỉ lệ với $y$ (tạo gia tốc $y'' = -\omega^2 y$). Hàm nào lấy đạo hàm hai lần lại ra chính nó nhưng đổi dấu? Đó chính là sóng $\sin(\omega t)$ và $\cos(\omega t)$!

:::visual ode-slope-field | Trường hướng của phương trình vi phân
Chọn mô hình rồi kéo điểm ban đầu trên đồ thị để xem nghiệm uốn theo các mũi tên chỉ hướng.
:::

:::theorem Phương trình Vi phân tách biến & Các mô hình kinh điển
**1. ODE tách biến (Separable ODE):** Phương trình dạng $\frac{dy}{dt} = g(t) h(y)$ được giải bằng cách dồn hết $y$ sang vế trái, $t$ sang vế phải rồi lấy tích phân hai vế:

$$\int \frac{1}{h(y)}\,dy = \int g(t)\,dt$$

**2. Ba mô hình ODE cơ bản:**
- **Tăng trưởng / Phân rã mũ:**
  $$\frac{dy}{dt} = k y \implies y(t) = y_0 e^{kt}$$
- **Định luật nguội Newton** (với nhiệt độ môi trường không đổi $T_{\text{env}}$ và $k > 0$):
  $$\frac{dT}{dt} = -k(T - T_{\text{env}}) \implies T(t) = T_{\text{env}} + (T_0 - T_{\text{env}}) e^{-kt}$$
- **Dao động điều hòa:**
  $$y'' + \omega^2 y = 0 \implies y(t) = A\cos(\omega t) + B\sin(\omega t)$$
:::

:::example Ví dụ từng bước: Giải ODE tách biến & Tính nhiệt độ ly cà phê
**Ví dụ 1: Giải phương trình tách biến cho phân rã phóng xạ $\frac{dy}{dt} = -k y$ với $y(0) = 100\text{ g}$ và chu kỳ bán rã $T_{1/2} = 5\text{ ngày}$.**
1. **Tách biến hai vế ($y > 0$):**
   $$\frac{1}{y}\,dy = -k\,dt$$
2. **Lấy tích phân hai vế:**
   $$\int \frac{1}{y}\,dy = \int -k\,dt \implies \ln y = -kt + C_1$$
3. **Mũ hóa hai vế và áp dụng điều kiện ban đầu $y(0) = 100$:**
   $$y(t) = e^{C_1} e^{-kt} = y_0 e^{-kt} = 100 e^{-kt}$$
4. **Tìm hằng số phân rã $k$ từ chu kỳ bán rã $y(5) = 50$:**
   $$50 = 100 e^{-5k} \implies e^{-5k} = 0{,}5 \implies k = \frac{\ln 2}{5} \approx 0{,}1386\text{ ngày}^{-1}$$
   Vậy khối lượng còn lại sau $t$ ngày là $y(t) = 100 \cdot (0{,}5)^{t/5}\text{ g}$.

**Ví dụ 2: Dự đoán nhiệt độ ly cà phê bằng Định luật nguội Newton.**
Một ly cà phê mới pha có nhiệt độ $T_0 = 90^\circ\text{C}$ được đặt trong căn phòng điều hòa $T_{\text{env}} = 25^\circ\text{C}$. Biết sau $5$ phút, nhiệt độ ly cà phê giảm xuống còn $65^\circ\text{C}$. Hỏi sau $10$ phút kể từ lúc pha, ly cà phê còn bao nhiêu độ?

1. **Thiết lập phương trình theo Định luật nguội Newton:**
   $$T(t) = 25 + (90 - 25)e^{-kt} = 25 + 65 e^{-kt}$$
2. **Dùng dữ kiện tại $t = 5$ phút ($T(5) = 65$) để tìm hệ số $e^{-5k}$:**
   $$65 = 25 + 65 e^{-5k} \implies 65 e^{-5k} = 40 \implies e^{-5k} = \frac{40}{65} = \frac{8}{13}$$
3. **Tính nhiệt độ tại $t = 10$ phút (chú ý $e^{-10k} = (e^{-5k})^2$ mà không cần tính số lẻ $\ln$):**
   $$T(10) = 25 + 65 e^{-10k} = 25 + 65 \left(\frac{8}{13}\right)^2 = 25 + 65 \cdot \frac{64}{169} = 25 + \frac{320}{13} \approx 25 + 24{,}62 = 49{,}62^\circ\text{C}$$
   Sau $10$ phút, ly cà phê đã nguội xuống còn khoảng **$49{,}6^\circ\text{C}$** — vừa đủ ấm để thưởng thức!
:::

:::diagram ex-ode-cooling | Ly cà phê nguội từ 90°C về nhiệt độ phòng 25°C: sau 5 phút còn 65°C, sau 10 phút còn khoảng 49,6°C.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Hầu hết các định luật nền tảng của khoa học đều viết dưới dạng phương trình vi phân:
- **Dự báo dịch tễ & Sinh thái:** Mô hình SIR (nhóm chưa nhiễm – đang nhiễm – đã hồi phục) là hệ phương trình vi phân giúp dự báo đỉnh dịch bệnh và hiệu quả của vắc-xin.
- **Dự báo thời tiết, Hàng không & Robot:** Tên lửa đẩy, hệ thống treo ô tô, cánh tay robot và mô hình khí hậu toàn cầu đều giải các hệ ODE/PDE liên tục trên siêu máy tính.
- **Tài chính định lượng & AI thế hệ mới:** Phương trình vi phân ngẫu nhiên điều khiển định giá tài sản, còn *Neural ODE* và *Diffusion Models* (AI tạo ảnh) biến nhiễu thành hình ảnh sắc nét bằng cách giải ngược một phương trình vi phân!

Khám phá toàn bộ chuỗi kiến thức dẫn tới phương trình vi phân:
- Hiểu định nghĩa đạo hàm và tích phân khởi đầu cho ODE tại [Đạo hàm & Tích phân: Cuộc chiến Newton vs. Leibniz](/math/thpt/calculus-newton-leibniz).
- Ôn lại kỹ thuật tích phân để giải ODE tách biến trong [Tích phân & Kỹ thuật tính: Đổi biến, từng phần & Thể tích](/math/thpt/integrals-and-techniques).
- Xem cách xấp xỉ nghiệm ODE khi không giải tay được bằng [Chuỗi Taylor & Xấp xỉ hàm số](/math/university/taylor-series-and-approximations).
- Mở rộng sang phương trình đạo hàm riêng nhiều biến số tại [Giải tích nhiều biến & Gradient: La bàn leo núi của AI](/math/university/multivariable-calculus-gradients).

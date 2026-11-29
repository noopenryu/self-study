---
title: "Tích phân & Kỹ thuật tính: Đổi biến, Từng phần & Thể tích (Integrals)"
subtitle: "Từ phép xếp lát cắt của Archimedes đến nghệ thuật chạy ngược bánh răng Chain Rule và đo thể tích khối tròn xoay"
description: "Hiểu trực giác tích phân qua đồng hồ đo lưu lượng nước, cách đổi biến số để thay đơn vị đo gọn gàng, tích phân từng phần chia gánh nặng và xếp lát đồng xu tính thể tích."
level: "thpt"
era: "~250 TCN – 1854"
mathematician: "Archimedes & Bernhard Riemann"
categoryId: "math-thpt-calculus-prob"
difficulty: 2
sortOrder: 4
tags:
  - "tích phân"
  - "đổi biến số"
  - "tích phân từng phần"
  - "thể tích tròn xoay"
  - "Archimedes"
  - "Riemann"
---

:::story Chiếc cân vô hình của Archimedes và tổng chữ nhật của Riemann
Khoảng năm 250 TCN tại thành Syracuse, nhà bác học **Archimedes** viết một bức thư gửi người bạn ở Alexandria tiết lộ "Phương pháp" (*The Method*) bí mật giúp ông tìm ra thể tích hình cầu, hình nón và diện tích parabol trước bất kỳ ai khác: ông tưởng tượng cắt vật thể thành vô số lát cắt mỏng như tờ giấy rồi đem "cân" trên một chiếc đòn bẩy tưởng tượng! Cuốn sách chép tay đó thất lạc suốt hàng thế kỷ, thậm chí bị cạo chữ để chép kinh cầu nguyện lên trên (*Archimedes Palimpsest*), mãi đến năm 1906 mới được phát hiện lại ở Istanbul.

Gần hai thiên niên kỷ sau Archimedes, nhà toán học Đức **Bernhard Riemann** vào năm 1854 đã biến ý tưởng cắt lát trực giác ấy thành định nghĩa chuẩn mực ngày nay mang tên **Tích phân Riemann**: chia đoạn $[a, b]$ thành các cột chữ nhật hẹp, tính tổng diện tích rồi lấy giới hạn khi bề rộng lát cắt tiến về $0$. Dù lý thuyết chặt chẽ thuộc về Riemann, linh hồn của các kỹ thuật tính tích phân vẫn là tư duy đảo ngược khéo léo các quy tắc đạo hàm.
:::

:::mathematician Archimedes & Bernhard Riemann | ~287–212 TCN (Hy Lạp) • 1826–1866 (Đức)
**Archimedes thành Syracuse** là nhà toán học và kỹ sư vĩ đại nhất thời Cổ đại; ông sử dụng ý tưởng cộng dồn các lát cắt vô cùng mỏng sớm hơn châu Âu cận đại gần 2000 năm. **Bernhard Riemann** dù chỉ sống 39 năm nhưng đã định hình toán học hiện đại trên nhiều mặt trận: từ định nghĩa chặt chẽ tích phân Riemann, hình học phi Euclid (nền tảng cho Thuyết Tương đối của Einstein) cho tới Giả thuyết Riemann lừng danh.
:::

:::timeline Dòng thời gian lịch sử
- **~250 TCN** — Archimedes tính diện tích parabol và thể tích hình cầu bằng cách chia nhỏ thành vô số lát cắt song song.
- **1635** — Bonaventura Cavalieri công bố "Nguyên lý các phần không thể chia" (*Indivisibles*), khẳng định hai khối có tiết diện ngang bằng nhau ở mọi độ cao thì có thể tích bằng nhau.
- **1675–1686** — Leibniz đặt ký hiệu $\int f(x)\,dx$ và cùng Newton chứng minh tích phân là phép toán ngược của đạo hàm.
- **1854** — Bernhard Riemann đưa ra định nghĩa tổng Riemann chặt chẽ, mở rộng tích phân cho cả các hàm số có điểm gián đoạn.
:::

## Hiểu bản chất thật đơn giản

Nếu đạo hàm giống như nhìn công-tơ-mét để biết tốc độ tức thời, thì **Tích phân** giống như nhìn **đồng hồ đo lưu lượng nước** chảy vào bể theo từng giây $f(t)$ rồi tính xem sau khoảng thời gian từ $a$ đến $b$, trong bể có tổng cộng bao nhiêu lít nước: mỗi giây nước chảy thêm một cột $f(t)\Delta t$, cộng dồn hết lại chính là $\int_a^b f(t)\,dt$.

:::visual riemann-and-revolution | Tổng Riemann và khối tròn xoay
Kéo số hình chữ nhật $n$, đổi trái/phải/giữa, rồi xem lát đồng xu xếp thành khối tròn xoay.
:::

Tuy nhiên, tìm nguyên hàm khó hơn lấy đạo hàm rất nhiều — giống như cho bạn một đống bánh vụn và bảo lắp lại thành chiếc bánh nguyên vẹn. Để giải quyết, người ta dùng ba kỹ thuật đầy trực giác:

1. **Đổi biến số ($u$-substitution) — Chạy ngược bánh răng Chain Rule:**
   Khi gặp biểu thức lồng nhau rắc rối như $\int 2x\cos(x^2)\,dx$, đừng hoảng! Hãy nhận ra $2x\,dx$ chính là vi phân $d(x^2)$ — tốc độ quay của bánh răng bên trong $u = x^2$. Khi đổi sang "đơn vị đo mới" $u = x^2$, toàn bộ phần rườm rà $2x\,dx$ biến gọn thành $du$, bài toán rút về $\int \cos u\,du$ siêu dễ!
2. **Tích phân từng phần — Chia gánh nặng từ quy tắc tích:**
   Xuất phát trực tiếp từ đạo hàm một tích $(uv)' = u'v + uv'$. Lấy tích phân hai vế rồi chuyển vế, ta thu được công thức $\int u\,dv = uv - \int v\,du$. Nếu tích $u \cdot v'$ quá khó tính, ta chuyển "gánh nặng đạo hàm" sang $u$ (chọn $u$ là hàm đạo hàm đi sẽ đơn giản dần, như $x$ hay $\ln x$) và đẩy "phần dễ lấy nguyên hàm" cho $dv$ (như $e^x, \sin x, \cos x$).
3. **Thể tích khối tròn xoay — Xếp chồng lát đồng xu:**
   Khi quay đường cong $y = f(x)$ quanh trục $Ox$, tại mỗi vị trí $x$ đường cong vẽ ra một "đồng xu" hình tròn bán kính $R = |f(x)|$ và độ dày siêu mỏng $dx$. Thể tích một đồng xu là diện tích đáy nhân chiều dày: $\pi [f(x)]^2\,dx$. Xếp chồng tất cả các đồng xu từ $a$ đến $b$ lại, ta có ngay thể tích toàn khối!

:::theorem Tổng Riemann, Đổi biến, Từng phần & Thể tích tròn xoay
**1. Tổng Riemann:** Với $a = x_0 < x_1 < \dots < x_n = b$ và $\Delta x_k = x_k - x_{k-1}$:

$$\int_a^b f(x)\,dx = \lim_{\max \Delta x_k \to 0} \sum_{k=1}^{n} f(x_k^*)\Delta x_k$$

**2. Phương pháp đổi biến số ($u$-substitution):** Đặt $u = g(x) \implies du = g'(x)\,dx$:

$$\int f\big(g(x)\big) g'(x)\,dx = \int f(u)\,du$$

**3. Công thức tích phân từng phần:**

$$\int u\,dv = uv - \int v\,du$$

**4. Thể tích khối tròn xoay quanh trục $Ox$:** Quay hình phẳng giới hạn bởi $y = f(x)$, trục $Ox$, $x = a$, $x = b$:

$$V = \pi \int_a^b [f(x)]^2\,dx$$
:::

:::example Ví dụ từng bước: Đổi biến, Từng phần & Chứng minh thể tích hình nón
**Ví dụ 1: Tính $I_1 = \int 2x\cos(x^2)\,dx$ bằng đổi biến số.**
1. **Nhận diện bánh răng trong:** Thấy $x^2$ nằm bên trong $\cos(\cdot)$, và đạo hàm của $x^2$ là $2x$ đang đứng ngay bên ngoài!
2. **Đặt biến mới:** Đặt $u = x^2 \implies du = 2x\,dx$.
3. **Thay vào tích phân & hoàn trả biến cũ:**
   $$I_1 = \int \cos(u)\,du = \sin(u) + C = \sin(x^2) + C$$

**Ví dụ 2: Tính $I_2 = \int x e^x\,dx$ bằng tích phân từng phần.**
1. **Chọn vai trò chia gánh nặng:** Chọn $u = x$ (vì đạo hàm $x$ thành $1$, biến mất!) và $dv = e^x\,dx$ (vì nguyên hàm $e^x$ vẫn là $e^x$, không phức tạp thêm).
2. **Tính $du$ và $v$:**
   $$u = x \implies du = dx; \qquad dv = e^x\,dx \implies v = e^x$$
3. **Áp dụng $\int u\,dv = uv - \int v\,du$:**
   $$I_2 = x e^x - \int e^x\,dx = x e^x - e^x + C = (x - 1)e^x + C$$

**Ví dụ 3: Chứng minh công thức thể tích hình nón $V_{\text{nón}} = \frac{1}{3}\pi R^2 h$ bằng xếp lát đồng xu.**
1. **Dựng hình nón từ tam giác vuông quay quanh trục $Ox$:** Đặt đỉnh nón tại gốc $O(0,0)$, trục nón dọc theo trục $Ox$ từ $x = 0$ đến $x = h$, bán kính đáy tại $x = h$ là $R$. Đường sinh đi qua $(0,0)$ và $(h, R)$ có phương trình đường thẳng là:
   $$y = f(x) = \frac{R}{h}x$$
2. **Tính thể tích bằng cách xếp chồng các lát đồng xu bán kính $y$ từ $0$ đến $h$:**
   $$V = \pi \int_0^h \left(\frac{R}{h}x\right)^2 dx = \pi \frac{R^2}{h^2} \int_0^h x^2\,dx$$
3. **Lấy nguyên hàm và thay cận:**
   $$V = \pi \frac{R^2}{h^2} \left[\frac{x^3}{3}\right]_0^h = \pi \frac{R^2}{h^2} \cdot \frac{h^3}{3} = \frac{1}{3}\pi R^2 h$$
Công thức hình học quen thuộc từ cấp 2 hiện ra hoàn toàn tự nhiên chỉ sau ba dòng xếp lát tích phân!
:::

:::diagram ex-integral-cone | Thể tích hình nón từ các lát đồng xu
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Tích phân là công cụ không thể thiếu mỗi khi ta cần cộng dồn một đại lượng thay đổi liên tục:
- **Vật lý & Kỹ thuật:** Tính công cơ học khi lực thay đổi theo quãng đường, tính trọng tâm vật thể bất kỳ, hay tính thể tích bồn chứa có hình dạng cong phức tạp.
- **Xác suất & Khoa học dữ liệu:** Diện tích dưới đường cong mật độ xác suất (như phân phối Chuẩn) chính là tích phân cho biết khả năng một biến cố xảy ra trong một khoảng giá trị.
- **Xử lý tín hiệu & Đồ họa máy tính:** Tích phân giúp lọc nhiễu tín hiệu trong bộ biến đổi Fourier và tính lượng ánh sáng phản xạ toàn phần trong thuật toán *Ray Tracing* tạo hình ảnh 3D chân thực.

Để kết nối liền mạch kiến thức tích phân với các chương tiếp theo:
- Nắm vững cầu nối giữa đạo hàm và tích phân tại [Đạo hàm & Tích phân: Cuộc chiến Newton vs. Leibniz](/math/thpt/calculus-newton-leibniz).
- Ôn lại phép nhân tỉ số truyền động đằng sau kỹ thuật đổi biến tại [Đạo hàm & Tối ưu hóa: Leo núi và hệ bánh răng](/math/thpt/derivatives-and-optimization).
- Xem cách tích phân dùng trực giao tách sóng tại [Chuỗi & Biến đổi Fourier: Bản giao hưởng sóng Sin](/math/university/fourier-analysis).
- Khám phá cách biến mọi hàm khó tính nguyên hàm thành đa thức dễ tính bằng [Chuỗi Taylor & Xấp xỉ hàm số](/math/university/taylor-series-and-approximations).

---
title: "Giải tích nhiều biến & Gradient: La bàn leo núi của AI (Multivariable Calculus)"
subtitle: "Từ bản đồ địa hình 3D của Euler và Lagrange đến thuật toán Gradient Descent đang huấn luyện mọi mô hình trí tuệ nhân tạo"
description: "Hiểu trực quan đạo hàm riêng, vector Gradient như chiếc la bàn chỉ thẳng hướng dốc nhất, đạo hàm theo hướng và tích phân kép xếp cột đất đo thể tích quả núi."
level: "university"
era: "1734 – 1847"
mathematician: "Leonhard Euler, Joseph-Louis Lagrange & Carl Friedrich Gauss"
categoryId: "math-uni-calculus"
difficulty: 3
sortOrder: 2
tags:
  - "giải tích nhiều biến"
  - "đạo hàm riêng"
  - "Gradient"
  - "Gradient Descent"
  - "tích phân kép"
  - "trí tuệ nhân tạo"
---

:::story Khi đường cong một chiều bước ra không gian nhiều chiều
Trong giải tích phổ thông, mọi thứ chỉ chạy trên một đường ray duy nhất: thay đổi $x$, quan sát $y = f(x)$. Nhưng thế giới thực chưa bao giờ đơn giản như vậy! Nhiệt độ trên một tấm kim loại phụ thuộc vào cả hai tọa độ $(x, y)$; lợi nhuận của một công ty phụ thuộc vào giá bán, chi phí quảng cáo và lương nhân công; còn sai số của một mô hình trí tuệ nhân tạo ngày nay phụ thuộc vào hàng tỷ trọng số $w_1, w_2, \dots, w_n$ cùng lúc!

Vào thế kỷ XVIII, **Leonhard Euler** và **Joseph-Louis Lagrange** bắt đầu mở rộng đạo hàm sang hàm nhiều biến khi nghiên cứu cơ học chất lỏng và hình học mặt cong. Đến năm 1847, nhà toán học **Augustin-Louis Cauchy** lần đầu đề xuất phương pháp dò bước xuống dốc theo hướng đối diện của độ dốc cực đại — tiền thân trực tiếp của thuật toán **Gradient Descent** đang vận hành hầu hết các hệ thống Học sâu (*Deep Learning*) ngày nay.
:::

:::mathematician Leonhard Euler, Joseph-Louis Lagrange & Carl Friedrich Gauss | 1707–1783 • 1736–1813 • 1777–1855
**Leonhard Euler** đặt nền móng cho phép tính vi phân nhiều biến và định lý đối xứng đạo hàm riêng hỗn hợp. **Joseph-Louis Lagrange** phát minh phương pháp nhân tử Lagrange để tối ưu hóa khi có ràng buộc. **Carl Friedrich Gauss** ("Hoàng tử của các nhà toán học") mở rộng giải tích nhiều biến sang hình học vi phân mặt cong, lý thuyết trường và các định lý tích phân bội nền tảng cho vật lý điện từ.
:::

:::timeline Dòng thời gian lịch sử
- **1734–1740** — Leonhard Euler và Alexis Clairaut phát triển đạo hàm riêng (ký hiệu hiện đại $\partial$ do Legendre dùng năm 1786 và Jacobi phổ biến năm 1841).
- **1788** — Lagrange xuất bản *Mécanique analytique*, đưa nhân tử Lagrange và giải tích nhiều biến thành ngôn ngữ chuẩn của vật lý.
- **1807** — Joseph Fourier áp dụng tích phân bội và phương trình đạo hàm riêng vào bài toán truyền nhiệt.
- **1847** — Augustin-Louis Cauchy mô tả phương pháp hạ độ dốc (*method of steepest descent*), đặt nền móng cho thuật toán Gradient Descent hiện đại.
:::

## Hiểu bản chất thật đơn giản

Hãy hình dung một bề mặt $z = f(x, y)$ là một **ngọn núi 3D**: $x$ là tọa độ Đông–Tây, $y$ là tọa độ Bắc–Nam, và $z$ là độ cao tại điểm bạn đang đứng.

1. **Đạo hàm riêng $\frac{\partial f}{\partial x}$ và $\frac{\partial f}{\partial y}$ — Khóa một hướng để đo hướng kia:**
   Đứng trên sườn núi, bạn có vô số hướng để bước. Muốn đo độ dốc đơn giản như giải tích 1 biến, bạn chỉ việc **khóa cứng tọa độ Bắc–Nam ($y$ giữ làm hằng số)** rồi bước thử về hướng Đông: độ dốc bạn cảm nhận được chính là đạo hàm riêng theo $x$, ký hiệu $\frac{\partial f}{\partial x}$. Tương tự, giữ nguyên $x$ và bước về hướng Bắc cho bạn $\frac{\partial f}{\partial y}$.
2. **Vector Gradient $\nabla f$ — Chiếc la bàn chỉ hướng dốc nhất:**
   Gộp hai độ dốc theo trục Đông và trục Bắc thành một mũi tên vector: $\nabla f = \left(\frac{\partial f}{\partial x}, \frac{\partial f}{\partial y}\right)$. Điều kỳ diệu là mũi tên $\nabla f$ này luôn chỉ **thẳng tắp về phía sườn núi dốc đứng nhất đi lên**!
   - Nếu bạn bị lạc trong sương mù và muốn **xuống đáy thung lũng nhanh nhất**, chỉ cần bước ngược chiều mũi tên la bàn — tức là đi theo hướng **$-\nabla f$**! Đây chính xác là cơ chế của **Gradient Descent** trong AI: hàm $f$ là mức độ "sai số" của AI, và máy tính cập nhật bộ tham số theo bước $\mathbf{w}_{\text{mới}} = \mathbf{w}_{\text{cũ}} - \eta \nabla f$ (với $\eta$ là độ dài bước chân, gọi là *learning rate*).
3. **Tích phân kép $\iint f(x, y)\,dx\,dy$ — Xếp cột đất vuông đo thể tích núi:**
   Thay vì lát chữ nhật mảnh như trong 2D, hãy chia bản đồ đáy thành lưới các ô vuông nhỏ diện tích $dx\,dy$. Trên mỗi ô vuông dựng một **cột đất hình hộp đứng** có chiều cao $f(x, y)$. Cộng thể tích tất cả các cột đất dọc theo hàng rồi cộng tất cả các hàng lại (Định lý Fubini), ta thu được toàn bộ thể tích phần không gian nằm dưới bề mặt quả núi!

:::visual gradient-descent-contour | Leo xuống thung lũng bằng Gradient Descent
Chạm vào bản đồ đường mức để chọn điểm xuất phát, chỉnh tốc độ học rồi bấm Chạy để xem từng bước đi ngược chiều gradient.
:::

:::theorem Đạo hàm riêng, Vector Gradient, Đạo hàm theo hướng & Tích phân kép
**1. Vector Gradient** của hàm hai biến $f(x, y)$ khả vi:

$$\nabla f(x, y) = \left( \frac{\partial f}{\partial x},\; \frac{\partial f}{\partial y} \right)$$

**2. Đạo hàm theo hướng** dọc theo vector đơn vị $\mathbf{u} = (u_1, u_2)$ ($|\mathbf{u}| = 1$):

$$D_{\mathbf{u}} f = \nabla f \cdot \mathbf{u} = |\nabla f| \cos\theta$$

Vì $\cos\theta$ đạt cực đại bằng $1$ khi $\theta = 0^\circ$ ($\mathbf{u}$ cùng hướng $\nabla f$) và cực tiểu bằng $-1$ khi $\theta = 180^\circ$ ($\mathbf{u}$ ngược hướng $\nabla f$), nên:
- $\nabla f$ chỉ hướng **tăng nhanh nhất** (tốc độ tăng $= |\nabla f|$).
- $-\nabla f$ chỉ hướng **giảm nhanh nhất** (hướng đi của *Gradient Descent*).

**3. Định lý Fubini cho tích phân kép** trên hình chữ nhật $D = [a, b] \times [c, d]$:

$$\iint_D f(x, y)\,dx\,dy = \int_a^b \left( \int_c^d f(x, y)\,dy \right) dx = \int_c^d \left( \int_a^b f(x, y)\,dx \right) dy$$
:::

:::example Ví dụ từng bước: 1 bước Gradient Descent & Tính tích phân kép
**Ví dụ 1: Tìm Gradient của thung lũng $f(x, y) = x^2 + 3y^2$ và chạy 1 bước Gradient Descent.**
Hàm $f(x, y) = x^2 + 3y^2$ giống như một chiếc bát elip có đáy thấp nhất tại $(0, 0)$. Giả sử ta đang đứng ở điểm xuất phát $(x_0, y_0) = (2, 1)$ với tốc độ học (bước nhảy) $\eta = 0{,}1$.

1. **Tính hai đạo hàm riêng (coi biến còn lại là hằng số):**
   $$\frac{\partial f}{\partial x} = 2x + 0 = 2x, \qquad \frac{\partial f}{\partial y} = 0 + 6y = 6y$$
2. **Lập vector Gradient tại điểm $(2, 1)$:**
   $$\nabla f(x, y) = (2x,\; 6y) \implies \nabla f(2, 1) = (2\cdot 2,\; 6\cdot 1) = (4,\; 6)$$
   Giá trị hàm tại chỗ đứng ban đầu là $f(2, 1) = 2^2 + 3(1^2) = 7$.
3. **Bước ngược chiều Gradient một đoạn $\eta = 0{,}1$:**
   $$(x_1, y_1) = (2, 1) - 0{,}1 \cdot (4, 6) = (2 - 0{,}4,\; 1 - 0{,}6) = (1{,}6,\; 0{,}4)$$
4. **Kiểm tra độ cao mới:**
   $$f(1{,}6,\; 0{,}4) = (1{,}6)^2 + 3(0{,}4)^2 = 2{,}56 + 0{,}48 = 3{,}04$$
   Chỉ sau đúng một bước theo hướng $-\nabla f$, độ cao đã giảm ngoạn mục từ $7$ xuống $3{,}04$, tiến sát hơn hẳn về đáy thung lũng $(0, 0)$!

**Ví dụ 2: Tính thể tích dưới mặt $f(x, y) = x + 2y$ trên hình chữ nhật $D = [0, 2] \times [0, 1]$.**
1. **Áp dụng Định lý Fubini, tích phân theo $y$ trước (giữ $x$ làm hằng số):**
   $$I = \int_0^2 \left( \int_0^1 (x + 2y)\,dy \right) dx$$
2. **Tính tích phân lớp bên trong theo $y$:**
   $$\int_0^1 (x + 2y)\,dy = \Big[ xy + y^2 \Big]_{y=0}^{y=1} = (x \cdot 1 + 1^2) - 0 = x + 1$$
3. **Tính tiếp tích phân lớp ngoài theo $x$:**
   $$I = \int_0^2 (x + 1)\,dx = \left[ \frac{x^2}{2} + x \right]_0^2 = \left(\frac{4}{2} + 2\right) - 0 = 4$$
   Thể tích khối trụ vát nằm dưới mặt phẳng trên miền $[0,2]\times[0,1]$ bằng đúng $4$ đơn vị thể tích.
:::

:::diagram ex-grad-step | Một bước Gradient Descent từ (2, 1) xuống (1,6; 0,4): độ cao giảm từ 7 xuống 3,04.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Giải tích nhiều biến là ngôn ngữ chuẩn mực để mô tả bất kỳ hệ thống phức tạp nào ngoài đời thực:
- **Học sâu & AI tạo sinh:** Các mô hình ngôn ngữ lớn tối ưu hóa hàm mất mát trong không gian hàng tỷ chiều bằng biến thể của Gradient Descent (*Adam*, *SGD*) kết hợp phép nhân ma trận.
- **Đồ họa 3D & Vật lý trường:** Vector pháp tuyến mặt cong, trường điện từ (Phương trình Maxwell) và dòng chảy khí động học đều được viết bằng toán tử $\nabla$ (Gradient, Divergence, Curl).
- **Kinh tế lượng & Tối ưu tài nguyên:** Tìm phân bổ vốn đầu tư tối ưu giữa nhiều danh mục dưới ràng buộc ngân sách bằng nhân tử Lagrange.

Xem thêm các bài học liên kết chặt chẽ với chủ đề này:
- Nền tảng đạo hàm 1 biến và Chain Rule tại [Đạo hàm & Tối ưu hóa: Leo núi và hệ bánh răng](/math/thpt/derivatives-and-optimization).
- Kết hợp đạo hàm riêng với phép biến đổi không gian vector trong [Đại số Tuyến tính: Ma trận & Trị riêng](/math/university/linear-algebra-matrices-eigenvalues).
- Bước tiếp theo từ tốc độ biến thiên sang mô hình hóa chuyển động tự nhiên tại [Phương trình Vi phân: Ngôn ngữ mô hình hóa tự nhiên](/math/university/differential-equations-modeling).

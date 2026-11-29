---
title: "Đạo hàm & Tối ưu hóa: Leo núi và hệ bánh răng (Derivatives & Optimization)"
subtitle: "Từ bài toán tìm đỉnh cao nhất của Fermat đến tư duy bánh răng xe đạp đằng sau quy tắc đạo hàm hàm hợp (Chain Rule)"
description: "Hiểu trực quan đạo hàm bậc một như độ dốc leo núi, đạo hàm bậc hai như độ cong mặt đường, quy tắc bánh răng cho hàm hợp và ứng dụng giải bài toán tối ưu thực tế."
level: "thpt"
era: "1636 – 1797"
mathematician: "Pierre de Fermat & Joseph-Louis Lagrange"
categoryId: "math-thpt-calculus-prob"
difficulty: 2
sortOrder: 3
tags:
  - "đạo hàm"
  - "cực trị"
  - "tối ưu hóa"
  - "Chain Rule"
  - "Fermat"
  - "Lagrange"
---

:::story Đường chân trời phẳng lặng trên đỉnh núi của Fermat
Mùa đông năm 1636 — gần ba mươi năm trước khi Newton trở về vườn táo Woolsthorpe — vị thẩm phán mê toán người Pháp **Pierre de Fermat** đã lặng lẽ gửi đi một bản thảo ngắn mang tên *Phương pháp tìm cực đại và cực tiểu*. Fermat nhận ra một quy luật hình học giản dị nhưng cực kỳ uy lực: khi bạn leo lên một ngọn đồi rồi đi xuống phía bên kia, con đường dốc lên ở sườn trái, dốc xuống ở sườn phải, và ngay tại **đỉnh cao nhất** (hoặc **đáy thung lũng thấp nhất**), mặt đất dưới chân bạn phải **nằm ngang hoàn toàn** trong một khoảnh khắc!

Nói theo ngôn ngữ sau này của **Joseph-Louis Lagrange** (người đặt ra ký hiệu dấu phẩy $f'(x)$ và $f''(x)$ quen thuộc mà chúng ta viết mỗi ngày), tại đỉnh núi và đáy thung lũng, độ dốc tiếp tuyến bằng $0$: $f'(x) = 0$. Phát minh của Fermat biến những bài toán tối ưu hóa hóc búa — từ làm sao đóng một chiếc thùng chứa được nhiều rượu nhất với ít gỗ nhất, cho tới làm sao huấn luyện một mạng nơ-ron AI đạt sai số nhỏ nhất — thành một quy trình giải phương trình cơ bản.
:::

:::mathematician Pierre de Fermat & Joseph-Louis Lagrange | 1607–1665 (Pháp) • 1736–1813 (Ý–Pháp)
**Pierre de Fermat** dù làm nghề luật sư và thẩm phán suốt đời vẫn được mệnh danh là "Hoàng tử của những nhà toán học nghiệp dư", là người tiên phong tìm cực trị bằng tiếp tuyến nằm ngang trước cả Newton và Leibniz. **Joseph-Louis Lagrange** là một trong những nhà toán học vĩ đại nhất thế kỷ XVIII: ông hệ thống hóa giải tích giải phóng khỏi hình học thuần túy, đặt ra ký hiệu $f'(x)$ (*hàm dẫn xuất — derivative*) và đồng sáng lập cơ học giải tích.
:::

:::timeline Dòng thời gian lịch sử
- **1636** — Pierre de Fermat tìm ra phương pháp "tương đẳng" (*adequality*) để xác định tiếp tuyến ngang tại điểm cực đại và cực tiểu.
- **1665–1675** — Newton và Leibniz chuẩn hóa các quy tắc tính đạo hàm cho tổng, tích, thương và hàm hợp (Chain Rule).
- **1755** — Leonhard Euler hệ thống hóa ký hiệu vi phân tỉ số $\frac{dy}{dx}$ và áp dụng vào các bài toán biến phân.
- **1797** — Joseph-Louis Lagrange xuất bản *Théorie des fonctions analytiques*, chính thức phổ biến ký hiệu $f'(x), f''(x)$ cho đạo hàm bậc một và bậc hai.
:::

## Hiểu bản chất thật đơn giản

Đừng học vẹt bảng công thức đạo hàm trước khi nhìn thấy bức tranh thực tế của nó. Hãy tưởng tượng đồ thị hàm số $y = f(x)$ là một **cung đường đèo núi** bạn đang đạp xe từ trái sang phải:

:::visual optimization-gears-peak | Tiếp tuyến lăn và bánh răng đạo hàm
Kéo điểm lăn dọc đường cong để thấy $f'=0$ ở đỉnh, rồi sang tab bánh răng để xem quy tắc dây chuyền.
:::

1. **Đạo hàm bậc nhất $f'(x)$ — La bàn độ dốc:**
   - Nếu $f'(x) > 0$: Bạn đang **leo dốc** (giá trị $y$ tăng khi $x$ tăng).
   - Nếu $f'(x) < 0$: Bạn đang **đổ dốc** (giá trị $y$ giảm khi $x$ tăng).
   - Nếu $f'(x) = 0$: Đường **bằng phẳng tạm thời** — có thể là đỉnh núi (cực đại), đáy thung lũng (cực tiểu), hoặc một chiếu nghỉ bằng phẳng giữa dốc (điểm uốn ngang).
2. **Đạo hàm bậc hai $f''(x)$ — Độ cong mặt đường (Cốc ngửa hay cốc úp):**
   Làm sao phân biệt điểm $f'(x_0) = 0$ là đỉnh hay đáy? Hãy xem độ dốc *đang thay đổi thế nào*:
   - Nếu $f''(x_0) > 0$: Độ dốc đang tăng từ âm sang dương — con đường cong võng xuống như **chiếc cốc đặt ngửa** $\cup$, vậy $x_0$ chắc chắn là **đáy thung lũng (cực tiểu)**!
   - Nếu $f''(x_0) < 0$: Độ dốc đang giảm từ dương sang âm — con đường vồng lên như **chiếc cốc úp ngược** $\cap$, vậy $x_0$ chắc chắn là **đỉnh núi (cực đại)**!
3. **Quy tắc hàm hợp (Chain Rule) — Hệ bánh răng xe đạp:**
   Giả sử bạn đạp pê-đan (tốc độ quay $x$), truyền qua đĩa xích trung gian $u = g(x)$, rồi kéo bánh sau quay $y = f(u)$. Nếu đĩa $u$ quay nhanh gấp $3$ lần bàn đạp ($\frac{du}{dx} = 3$), và bánh sau $y$ lại quay nhanh gấp $4$ lần đĩa $u$ ($\frac{dy}{du} = 4$), thì bánh sau quay nhanh gấp mấy lần bàn đạp? Chắc chắn là $4 \times 3 = 12$ lần!
   Đó là lý do đạo hàm hàm hợp đơn giản là **nhân các tỉ số truyền động lại với nhau**: $\frac{dy}{dx} = \frac{dy}{du} \cdot \frac{du}{dx}$.

:::theorem Quy tắc tính Đạo hàm & Điều kiện Cực trị Fermat
**1. Quy tắc tích, thương và hàm hợp (Chain Rule):** Với $u = u(x)$ và $v = v(x)$ khả vi:

$$(u \cdot v)' = u'v + uv', \qquad \left(\frac{u}{v}\right)' = \frac{u'v - uv'}{v^2} \quad (v \neq 0)$$

Với hàm hợp $y = f(u)$ và $u = g(x)$ (tư duy bánh răng):

$$\frac{dy}{dx} = \frac{dy}{du} \cdot \frac{du}{dx} \quad \Longleftrightarrow \quad \big(f(g(x))\big)' = f'(g(x)) \cdot g'(x)$$

**2. Điều kiện cần & đủ cho cực trị:**
- **Định lý Fermat (Điều kiện cần):** Nếu $f(x)$ đạt cực trị tại điểm trong $x_0$ và có đạo hàm tại đó, thì bắt buộc $f'(x_0) = 0$.
- **Tiêu chuẩn đạo hàm bậc hai (Điều kiện đủ):** Giả sử $f'(x_0) = 0$:
  - Nếu $f''(x_0) > 0$ (cốc ngửa) $\implies$ $x_0$ là điểm **cực tiểu** địa phương.
  - Nếu $f''(x_0) < 0$ (cốc úp) $\implies$ $x_0$ là điểm **cực đại** địa phương.
:::

:::example Ví dụ từng bước: Tối ưu hóa hộp bìa & Đạo hàm kiểu bánh răng
**Ví dụ 1: Cắt góc tấm bìa $20 \times 20\text{ cm}$ để hộp có thể tích lớn nhất.**
Từ một tấm bìa hình vuông cạnh $20\text{ cm}$, người ta cắt bỏ $4$ hình vuông nhỏ cạnh $x$ (cm) ở $4$ góc rồi gấp lên thành một chiếc hộp không nắp. Hỏi cắt $x$ bằng bao nhiêu để thể tích hộp lớn nhất?

1. **Thiết lập hàm mục tiêu & miền xác định:**
   - Sau khi cắt mỗi bên $x$, đáy hộp là hình vuông cạnh $(20 - 2x)$ và chiều cao là $x$.
   - Điều kiện hình học: $0 < x < 10$.
   - Thể tích hộp theo $x$:
     $$V(x) = x(20 - 2x)^2 = x(400 - 80x + 4x^2) = 4x^3 - 80x^2 + 400x$$
2. **Tìm điểm dừng $V'(x) = 0$ (đỉnh núi bằng phẳng):**
   $$V'(x) = 12x^2 - 160x + 400 = 0$$
   Chia hai vế cho $4$ được $3x^2 - 40x + 100 = 0$, phân tích $(3x - 10)(x - 10) = 0$, suy ra:
   $$x = \frac{10}{3}\text{ cm} \quad \text{hoặc} \quad x = 10\text{ cm (loại vì không tạo thành hộp)}$$
3. **Kiểm tra độ cong bằng $V''(x)$:**
   $$V''(x) = 24x - 160 \implies V''\left(\frac{10}{3}\right) = 24 \cdot \frac{10}{3} - 160 = 80 - 160 = -80 < 0$$
   Vì $V'' < 0$ (cốc úp), $x = \frac{10}{3}\text{ cm} \approx 3{,}33\text{ cm}$ đúng là **cực đại**, cho thể tích tối đa:
   $$V_{\max} = \frac{10}{3} \cdot \left(20 - \frac{20}{3}\right)^2 = \frac{16000}{27} \approx 592{,}59\text{ cm}^3$$

**Ví dụ 2: Tính đạo hàm của $y = (3x^2 + 1)^5$ bằng tư duy bánh răng.**
1. **Tách hai tầng bánh răng:** Đặt bánh răng trung gian $u = 3x^2 + 1$, khi đó bánh răng ngoài là $y = u^5$.
2. **Tính tỉ số truyền của từng cặp:**
   - Bánh răng ngoài theo $u$: $\dfrac{dy}{du} = 5u^4$.
   - Bánh răng trung gian theo $x$: $\dfrac{du}{dx} = 6x$.
3. **Nhân hai tỉ số truyền lại:**
   $$\frac{dy}{dx} = \frac{dy}{du} \cdot \frac{du}{dx} = 5u^4 \cdot 6x = 5(3x^2 + 1)^4 \cdot 6x = 30x(3x^2 + 1)^4$$
:::

:::diagram ex-opt-cardboard-box | Hộp bìa 20×20 cm đạt thể tích lớn nhất khi x = 10/3
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Tối ưu hóa bằng đạo hàm và quy tắc bánh răng Chain Rule là xương sống của kỹ thuật và công nghệ hiện đại:
- **Huấn luyện AI (Backpropagation):** Một mạng nơ-ron sâu có hàng tỷ tham số được xâu chuỗi qua nhiều lớp chính là một **hàm hợp khổng lồ**. Thuật toán Lan truyền ngược (*Backpropagation*) thực chất chỉ là áp dụng lặp đi lặp lại Chain Rule để nhân các tỉ số truyền sai số từ lớp cuối ngược về từng trọng số!
- **Thiết kế bao bì, khí động học & Kinh tế:** Từ thiết kế lon nước ngọt tốn ít nhôm nhất cho đến xác định mức giá bán tối đa hóa lợi nhuận cận biên, tất cả đều quay về giải $f'(x) = 0$.

Khám phá các bài viết liên quan để hoàn thiện bức tranh giải tích:
- Nền tảng giới hạn đứng sau định nghĩa đạo hàm tại [Giới hạn & Tính liên tục: Nghệ thuật nhìn qua kính lúp](/math/thpt/limits-and-continuity).
- Khởi nguồn lịch sử của đạo hàm và tích phân tại [Đạo hàm & Tích phân: Cuộc chiến Newton vs. Leibniz](/math/thpt/calculus-newton-leibniz).
- Đảo ngược bánh răng Chain Rule để tính nguyên hàm trong [Tích phân & Kỹ thuật tính: Đổi biến, từng phần & Thể tích](/math/thpt/integrals-and-techniques).
- Khi leo núi trong không gian 3D nhiều biến số cho AI, xem bài [Giải tích nhiều biến & Gradient: La bàn leo núi của AI](/math/university/multivariable-calculus-gradients).

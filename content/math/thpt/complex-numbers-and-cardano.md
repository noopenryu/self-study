---
title: "Số phức & Phương trình bậc ba bị nguyền rủa (Complex Numbers)"
subtitle: "Khi căn bậc hai của số âm không phải là 'lỗi toán học', mà là chiếc chìa khóa mở ra phương trình bậc ba và vật lý lượng tử"
description: "Từ cuộc đấu trí giải phương trình bậc ba thời Phục Hưng của Cardano và Bombelli đến công thức đẹp nhất toán học của Euler và nền tảng của điện tử, cơ học lượng tử."
level: "thpt"
era: "1545 – 1799"
mathematician: "Gerolamo Cardano, Rafael Bombelli & Euler"
categoryId: "math-thpt-algebra-trig"
difficulty: 2
sortOrder: 3
tags:
  - "số phức"
  - "đơn vị ảo"
  - "phương trình bậc ba"
  - "Gerolamo Cardano"
  - "Rafael Bombelli"
  - "Leonhard Euler"
---

:::story Bóng ma trong công thức bậc ba
Giữa thế kỷ XVI tại nước Ý thời Phục Hưng, các nhà toán học thường thách đấu nhau công khai trước đám đông để giành danh tiếng và vị trí giảng dạy tại đại học. Năm 1545, bác sĩ kiêm nhà toán học **Gerolamo Cardano** xuất bản kiệt tác *Ars Magna* (*Nghệ thuật vĩ đại*), công bố lần đầu tiên công thức giải tổng quát phương trình bậc ba — bí mật mà ông đã thề giữ kín khi học lại từ Niccolò Tartaglia.

Nhưng công thức này chứa một "lời nguyền" kỳ quái. Hãy xét phương trình rất hiền lành: $x^3 - 15x - 4 = 0$. Thử nhẩm nhanh, ai cũng thấy ngay $x = 4$ là nghiệm thật rành rành vì $4^3 - 15(4) - 4 = 64 - 60 - 4 = 0$. Thế nhưng khi lắp các hệ số vào công thức Cardano, thứ hiện ra lại là một con quái vật:

$$
x = \sqrt[3]{2 + \sqrt{-121}} + \sqrt[3]{2 - \sqrt{-121}}
$$

Thời bấy giờ, căn bậc hai của số âm bị coi là điều vô nghĩa, là "bóng ma" báo hiệu bài toán vô nghiệm. Vậy mà ở đây, hai "bóng ma" cộng lại phải cho ra con số $4$ hoàn toàn có thật! Suốt nhiều năm, các nhà toán học bối rối trước nghịch lý này, cho tới khi kỹ sư thủy lợi người Ý **Rafael Bombelli** quyết định làm một việc điên rồ: coi $\sqrt{-1}$ là một thực thể đại số hợp lệ và tính toán thẳng xuyên qua vùng đất cấm.
:::

:::mathematician Gerolamo Cardano & Rafael Bombelli | 1501–1576 & 1526–1572 • Ý
**Gerolamo Cardano** là một thiên tài đa ngành thời Phục Hưng — vừa là bác sĩ hàng đầu châu Âu, vừa viết những trang đầu tiên về xác suất, khớp nối truyền động cơ khí và đại số bậc cao. Còn **Rafael Bombelli** là kỹ sư thiết kế kênh đào người Bologna; trong cuốn *L'Algebra* (1572), bằng trực giác táo bạo, ông đã đặt ra bộ quy tắc cộng, nhân cho $\sqrt{-1}$ ("più di meno") để hóa giải nghịch lý phương trình bậc ba, mở đường cho khái niệm **số phức** (Complex Numbers).
:::

:::timeline Dòng thời gian lịch sử
- **~1515** — Scipione del Ferro tại Đại học Bologna tìm ra cách giải phương trình bậc ba dạng khuyết $x^3 + px = q$ nhưng giữ bí mật đến tận cuối đời.
- **1545** — Gerolamo Cardano xuất bản *Ars Magna*, công bố công thức giải phương trình bậc ba và bậc bốn, lần đầu đụng độ $\sqrt{-15}$ trong tính toán.
- **1572** — Rafael Bombelli xuất bản *L'Algebra*, chứng minh rằng thao tác đại số với $\sqrt{-1}$ giúp hai biểu thức chứa căn số âm triệt tiêu nhau để ra nghiệm thực $x = 4$.
- **1637** — René Descartes gọi các đại lượng kiểu $\sqrt{-1}$ là "số ảo" (*nombres imaginaires*) với hàm ý hoài nghi, từ đó lưu lại tên gọi *imaginary* tới ngày nay.
- **1748–1777** — Leonhard Euler ký hiệu đơn vị ảo là $i = \sqrt{-1}$ và chứng minh công thức $e^{i\theta} = \cos\theta + i\sin\theta$, nối liền đại số với lượng giác.
- **1799** — Carl Friedrich Gauss chứng minh Định lý cơ bản của Đại số trên tập số phức và cùng Caspar Wessel, Jean-Robert Argand phổ biến mặt phẳng phức.
:::

## Hiểu bản chất thật đơn giản

Tại sao cái tên "số ảo" (*imaginary number*) lại gây hiểu nhầm suốt hàng trăm năm? Bởi vì người ta cố gắng tìm số $i$ nằm ở đâu trên **trục số thực nằm ngang** — nơi chỉ có số dương ở bên phải và số âm ở bên trái. Khi nhân bất kỳ số thực nào với $-1$, nó lật ngược $180^\circ$ sang phía đối diện trên trục ngang. Một số bình phương lên bằng $-1$ đòi hỏi một phép biến đổi thực hiện **hai lần** thì thành quay $180^\circ$.

:::visual complex-rotation | Mặt phẳng phức: nhân là xoay
Kéo các điểm trên mặt phẳng Argand, thử nhân với $i$, nhân hai số phức và xoay theo $e^{i\theta}$.
:::

Câu trả lời đẹp đến ngỡ ngàng: **Phép nhân với $i$ chính là phép quay $90^\circ$ ngược chiều kim đồng hồ trong mặt phẳng hai chiều!**
- Bắt đầu từ số $1$ trên trục ngang (hướng Đông).
- Nhân với $i$ một lần: quay $90^\circ$ lên trục thẳng đứng (hướng Bắc) $\implies i$.
- Nhân với $i$ thêm lần nữa: quay thêm $90^\circ$ (tổng cộng $180^\circ$) sang hướng Tây $\implies i^2 = -1$.
- Nhân thêm lần thứ ba: quay xuống hướng Nam $\implies i^3 = -i$.
- Nhân lần thứ tư: quay đủ $360^\circ$ trở về đúng điểm xuất phát $\implies i^4 = 1$.

Vậy **số phức** $z = a + bi$ chẳng có gì ma mị cả: nó chỉ là **một điểm hoặc một vector hai chiều** trên mặt phẳng tọa độ, với $a$ là tọa độ ngang (phần thực) và $b$ là tọa độ dọc (phần ảo). Nỗi sợ $\sqrt{-1}$ biến mất ngay khi ta thoát khỏi cái nhìn một chiều trên đường thẳng và bước ra không gian hai chiều của mặt phẳng phức (Complex Plane).

:::theorem Định nghĩa, Dạng lượng giác & Công thức Euler
Đơn vị ảo $i$ được định nghĩa bởi tính chất $i^2 = -1$. Một số phức $z$ có dạng đại số $z = a + bi$ ($a, b \in \mathbb{R}$) và có thể biểu diễn trên mặt phẳng phức bằng độ dài (mô-đun) $r = |z| = \sqrt{a^2 + b^2}$ cùng góc quay (argument) $\theta$:

$$
z = a + bi = r(\cos\theta + i\sin\theta)
$$

Liên kết vĩ đại nhất của giải tích hiện đại là **Công thức Euler** (Euler's Formula):

$$
e^{i\theta} = \cos\theta + i\sin\theta
$$

Khi thay $\theta = \pi$, ta thu được **Đồng nhất thức Euler** (Euler's Identity) nối năm hằng số quan trọng nhất của toán học:

$$
e^{i\pi} + 1 = 0
$$

Nhờ dạng mũ $z = r e^{i\theta}$, phép nhân hai số phức $z_1 = r_1 e^{i\theta_1}$ và $z_2 = r_2 e^{i\theta_2}$ mang ý nghĩa hình học cực kỳ trong sáng: **nhân độ dài và cộng góc quay**:

$$
z_1 \cdot z_2 = (r_1 r_2) e^{i(\theta_1 + \theta_2)}
$$
:::

:::example Ví dụ từng bước: Rafael Bombelli giải mã phương trình $x^3 - 15x - 4 = 0$
Hãy tự tay thực hiện phép tính lịch sử của Bombelli năm 1572 để thấy công thức Cardano thực sự cho ra $x = 4$ như thế nào!

Công thức nghiệm ban đầu đưa ra:
$$x = \sqrt[3]{2 + \sqrt{-121}} + \sqrt[3]{2 - \sqrt{-121}}$$

1. **Tách đơn vị ảo $i = \sqrt{-1}$:**
   Vì $121 = 11^2$, ta viết lại:
   $$\sqrt{-121} = \sqrt{121 \cdot (-1)} = 11i$$
   Do đó:
   $$x = \sqrt[3]{2 + 11i} + \sqrt[3]{2 - 11i}$$
2. **Kiểm tra lập phương của $(2 + i)$:**
   Áp dụng hằng đẳng thức $(u + v)^3 = u^3 + 3u^2 v + 3uv^2 + v^3$ và quy tắc $i^2 = -1$, $i^3 = -i$:
   $$\begin{aligned}
   (2 + i)^3 &= 2^3 + 3(2^2)(i) + 3(2)(i^2) + i^3 \\
   &= 8 + 12i + 6(-1) + (-i) \\
   &= (8 - 6) + (12 - 1)i = 2 + 11i
   \end{aligned}$$
3. **Tương tự, kiểm tra lập phương của $(2 - i)$:**
   $$(2 - i)^3 = 8 - 12i + 6(-1) - (-i) = 2 - 11i$$
4. **Cộng hai căn bậc ba lại:**
   $$\sqrt[3]{2 + 11i} + \sqrt[3]{2 - 11i} = (2 + i) + (2 - i) = 4$$

Hai phần ảo $+i$ và $-i$ đã làm chiếc cầu nối trung gian trong không gian hai chiều rồi tự triệt tiêu hoàn toàn, trả lại nghiệm thực $x = 4$ chính xác tuyệt đối!
:::

:::diagram ex-complex-bombelli | Bombelli: phần ảo triệt tiêu, còn lại nghiệm x = 4
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Tưởng như sinh ra chỉ để giải câu đố phương trình bậc ba, số phức ngày nay lại là ngôn ngữ không thể thiếu của kỹ thuật và vật lý:
- **Kỹ thuật điện & Mạch xoay chiều:** Các kỹ sư dùng số phức (ký hiệu là $j$ để tránh nhầm với cường độ dòng điện $i$) để biểu diễn trở kháng của tụ điện và cuộn cảm, biến các phương trình vi phân mạch điện thành đại số đơn giản.
- **Vật lý lượng tử:** Phương trình Schrödinger mô tả hàm sóng $\psi(x, t)$ của mọi hạt cơ bản (electron, photon) sử dụng trực tiếp đơn vị ảo $i$: $i\hbar \frac{\partial \psi}{\partial t} = \hat{H}\psi$. Không có số phức, cơ học lượng tử sụp đổ.
- **Xử lý tín hiệu & Ảnh y tế:** Biến đổi Fourier dùng $e^{-i\omega t}$ để tách sóng não EEG, ảnh chụp cộng hưởng từ MRI và nén dữ liệu không dây Wi-Fi.

Để tiếp tục hành trình khám phá mối liên hệ sâu sắc giữa đại số, hình học và giải tích:
- Xem cách đại số bắt đầu từ việc giải phương trình bậc hai bằng hình học tại [Al-Khwarizmi và sự ra đời của Đại số](/math/thcs/al-khwarizmi-and-algebra).
- Ôn lại nền tảng hàm $\sin$ và $\cos$ trong công thức Euler qua [Lượng giác: Từ bản đồ bầu trời đến sóng âm](/math/thpt/trigonometry-and-astronomy).
- Tìm hiểu cách hằng số $e$ và hàm logarit gắn kết với bài toán tăng trưởng tại [Logarit — Phát minh kéo dài tuổi thọ nhà thiên văn](/math/thpt/logarithms-and-napier).
- Khám phá sức mạnh của công thức $e^{i\theta}$ khi phân tích mọi sóng tín hiệu trong [Phân tích Fourier](/math/university/fourier-analysis).

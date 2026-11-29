---
title: "Chuỗi Taylor & Xấp xỉ hàm số: Chiếc máy tính bỏ túi bên trong đa thức (Taylor Series)"
subtitle: "Làm thế nào một con chip chỉ biết cộng, trừ, nhân, chia có thể tính chính xác sin(0.37) hay e^(0.1)?"
description: "Khám phá ý tưởng xấp xỉ đường cong bằng đa thức từng bậc của Brook Taylor và Colin Maclaurin, cùng cú đột phá dẫn ra công thức đẹp nhất toán học của Leonhard Euler."
level: "university"
era: "1715 – 1748"
mathematician: "Brook Taylor, Colin Maclaurin & Leonhard Euler"
categoryId: "math-uni-calculus"
difficulty: 2
sortOrder: 1
tags:
  - "chuỗi Taylor"
  - "chuỗi Maclaurin"
  - "xấp xỉ đa thức"
  - "công thức Euler"
  - "giải tích"
---

:::story Bí mật bên trong chiếc máy tính bỏ túi
Khi bạn bấm `sin(0.37)` hay `e^(0.1)` trên điện thoại và màn hình hiện kết quả chỉ trong phần triệu giây, bạn có bao giờ tự hỏi: **bộ vi xử lý máy tính thực chất chỉ biết bốn phép tính số học cơ bản ($+, -, \times, \div$), làm sao nó tính được hàm lượng giác hay hàm mũ?** Máy tính không hề chứa một cuốn bảng tra vô tận các con số trong bộ nhớ!

Câu trả lời nằm ở một phát minh đầu thế kỷ XVIII của nhà toán học Anh **Brook Taylor** (công bố năm 1715) và nhà toán học Scotland **Colin Maclaurin** (hệ thống hóa năm 1742): mọi hàm số trơn tru — dù ngoằn ngoèo đến đâu như $\sin x, \cos x, e^x$ — đều có thể được **"bắt chước" chính xác đến mức tùy ý bằng một đa thức cộng trừ nhân chia thông thường**, miễn là ta ép đa thức đó khớp không chỉ vị trí, mà khớp cả vận tốc, gia tốc và mọi đạo hàm bậc cao hơn tại một điểm xuất phát!
:::

:::mathematician Brook Taylor, Colin Maclaurin & Leonhard Euler | 1685–1731 (Anh) • 1698–1746 (Scotland) • 1707–1783 (Thụy Sĩ)
**Brook Taylor** là người đặt nền móng tổng quát cho khai triển chuỗi lũy thừa tại điểm $a$ bất kỳ (*Methodus Incrementorum Directa et Inversa*, 1715). **Colin Maclaurin** — thần đồng vào đại học năm 11 tuổi và thành giáo sư năm 19 tuổi — khai thác trường hợp đặc biệt quanh $a = 0$ trong cuốn *Treatise of Fluxions*. **Leonhard Euler**, bậc thầy vĩ đại nhất thế kỷ XVIII, đã đưa chuỗi Taylor vượt qua ranh giới số thực để nối liền $e^x, \sin x, \cos x$ qua số ảo $i$.
:::

:::timeline Dòng thời gian lịch sử
- **1671** — James Gregory và Isaac Newton phát hiện các chuỗi lũy thừa riêng lẻ cho $\arctan x$, $\sin x$ và hàm mũ.
- **1715** — Brook Taylor công bố công thức tổng quát dùng đạo hàm mọi cấp để biến một hàm khả vi thành chuỗi đa thức.
- **1742** — Colin Maclaurin hệ thống hóa phép khai triển quanh gốc $a = 0$, tạo thành chuẩn mực giảng dạy gọi là Chuỗi Maclaurin.
- **1748** — Leonhard Euler xuất bản *Introductio in analysin infinitorum*, thay $x = i\theta$ vào chuỗi Taylor để chứng minh $e^{i\theta} = \cos\theta + i\sin\theta$.
:::

## Hiểu bản chất thật đơn giản

Hãy tưởng tượng bạn muốn chế tạo một **chiếc xe tự lái đa thức $P(x)$** bắt chước hoàn hảo quỹ đạo một đường cong $f(x)$ xuất phát từ điểm $x = a$. Bạn chỉ cần ép $P(x)$ khớp với $f(x)$ theo từng lớp thông tin:

- **Bậc 0 (Khớp vị trí):** Để hai đường chạm nhau tại $a$, đặt $P(a) = f(a)$. Lúc này $P(x)$ mới chỉ là một đường thẳng nằm ngang — đi ra khỏi $a$ một chút là lệch ngay.
- **Bậc 1 (Khớp vận tốc / độ dốc):** Ép tiếp $P'(a) = f'(a)$ bằng cách cộng thêm $f'(a)(x - a)$. Đây chính là **xấp xỉ tiếp tuyến** — rất giống đường cong ở ngay sát điểm $a$.
- **Bậc 2 (Khớp gia tốc / độ cong):** Để đường đa thức biết uốn lượn theo đúng độ cong của $f(x)$, ép $P''(a) = f''(a)$. Vì đạo hàm bậc hai của $(x - a)^2$ lòi ra số $2! = 2$, ta phải chia cho $2!$ để khớp đúng: cộng thêm $\frac{f''(a)}{2!}(x - a)^2$.
- **Bậc $n$ (Khớp độ giật và vô hạn cấp sau):** Cứ tiếp tục ép đạo hàm cấp $n$ trùng khớp: chia cho $n!$ để triệt tiêu hệ số rơi xuống khi lấy đạo hàm $n$ lần.

Càng thêm nhiều số hạng bậc cao, đa thức $P(x)$ càng ôm sát đường cong gốc $f(x)$ trên một khoảng rộng hơn. Và kỳ diệu hơn nữa: năm 1748, **Leonhard Euler** nhìn vào chuỗi Maclaurin của $e^x, \cos x$ và $\sin x$, nhận ra chúng giống hệt nhau nếu thay $x$ bằng $i\theta$ (với $i^2 = -1$): toàn bộ các số hạng mũ chẵn gom thành $\cos\theta$, toàn bộ các số hạng mũ lẻ gom thành $i\sin\theta$. Bốn hằng số vĩ đại nhất toán học ($e, i, \pi, 1, 0$) bỗng nhiên bắt tay nhau trong một phương trình duy nhất!

:::visual taylor-poly-fit | Ghép đa thức Taylor vào đường cong
Chọn hàm sin, cos hoặc e^x rồi kéo thanh bậc từ 0 đến 11 để xem đa thức bám sát đường cong thật đến đâu. Bấm Chạy để bậc tăng dần.
:::

:::theorem Chuỗi Taylor, Chuỗi Maclaurin & Công thức Euler
**1. Chuỗi Taylor** của hàm $f(x)$ khả vi vô hạn lần tại lân cận điểm $x = a$:

$$f(x) = \sum_{n=0}^{\infty} \frac{f^{(n)}(a)}{n!}(x - a)^n = f(a) + f'(a)(x-a) + \frac{f''(a)}{2!}(x-a)^2 + \frac{f'''(a)}{3!}(x-a)^3 + \cdots$$

**2. Chuỗi Maclaurin** (trường hợp riêng quanh $a = 0$) của các hàm cơ bản:

$$e^x = 1 + x + \frac{x^2}{2!} + \frac{x^3}{3!} + \frac{x^4}{4!} + \cdots \qquad (\forall x \in \mathbb{R})$$

$$\sin x = x - \frac{x^3}{3!} + \frac{x^5}{5!} - \frac{x^7}{7!} + \cdots \qquad (\forall x \in \mathbb{R})$$

$$\cos x = 1 - \frac{x^2}{2!} + \frac{x^4}{4!} - \frac{x^6}{6!} + \cdots \qquad (\forall x \in \mathbb{R})$$

$$\frac{1}{1 - x} = 1 + x + x^2 + x^3 + \cdots \qquad (|x| < 1)$$

**3. Công thức Euler** (sinh ra khi thay $x = i\theta$ vào chuỗi $e^x$):

$$e^{i\theta} = \cos\theta + i\sin\theta \quad \xrightarrow{\theta = \pi} \quad e^{i\pi} + 1 = 0$$
:::

:::example Ví dụ từng bước: Tính gần đúng $\cos(0{,}2)$ và $e^{0{,}1}$ kèm đánh giá sai số
**Ví dụ 1: Tính gần đúng $\cos(0{,}2)$ (radian) bằng đa thức Maclaurin bậc 4.**
1. **Viết khai triển Maclaurin của $\cos x$ đến bậc 4:**
   $$\cos x \approx 1 - \frac{x^2}{2!} + \frac{x^4}{4!} = 1 - \frac{x^2}{2} + \frac{x^4}{24}$$
2. **Thay $x = 0{,}2$ (chỉ dùng $+, -, \times, \div$):**
   $$\cos(0{,}2) \approx 1 - \frac{(0{,}2)^2}{2} + \frac{(0{,}2)^4}{24} = 1 - \frac{0{,}04}{2} + \frac{0{,}0016}{24} \approx 1 - 0{,}02 + 0{,}0000667 = 0{,}9800667$$
3. **Đánh giá sai số:** Chuỗi $\cos x$ là chuỗi đan dấu giảm dần, nên sai số khi dừng ở bậc 4 không vượt quá trị tuyệt đối của số hạng bị bỏ qua kế tiếp (bậc 6):
   $$\text{Sai số} \le \frac{(0{,}2)^6}{6!} = \frac{0{,}000064}{720} \approx 8{,}9 \times 10^{-8}$$
   Chỉ cần 3 số hạng, kết quả đã chính xác tới **7 chữ số thập phân** (giá trị thật $\cos(0{,}2) \approx 0{,}98006658$)!

**Ví dụ 2: Tính gần đúng $e^{0{,}1}$ bằng đa thức Maclaurin bậc 3 và ước lượng sai số Lagrange.**
1. **Dùng đa thức bậc 3 quanh $0$:**
   $$e^x \approx 1 + x + \frac{x^2}{2!} + \frac{x^3}{3!}$$
2. **Thay $x = 0{,}1$:**
   $$e^{0{,}1} \approx 1 + 0{,}1 + \frac{0{,}01}{2} + \frac{0{,}001}{6} = 1 + 0{,}1 + 0{,}005 + 0{,}0001667 \approx 1{,}105167$$
3. **Ước lượng sai số Lagrange:** Số hạng dư bậc 4 có dạng $R_3(x) = \frac{e^c}{4!}x^4$ với $0 < c < 0{,}1$. Vì $e^{0{,}1} < 2$, ta có:
   $$|R_3(0{,}1)| < \frac{2 \cdot (0{,}1)^4}{24} = \frac{0{,}0002}{24} \approx 8{,}3 \times 10^{-6}$$
   Sai số chưa tới một phần trăm nghìn, hoàn toàn chỉ bằng những phép cộng nhân sơ đẳng!
:::

:::diagram ex-taylor-cos-error | Sai số khi tính gần đúng cos(0,2) giảm cực nhanh theo bậc đa thức.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Chuỗi Taylor là một trong những "vũ khí thực dụng" mạnh nhất của khoa học tính toán và vật lý lý thuyết:
- **Thư viện toán học trong CPU & Phần mềm:** Mọi hàm `Math.sin()`, `Math.exp()` đều được tính bằng xấp xỉ đa thức thông minh (biến thể tối ưu của Taylor như đa thức Chebyshev) để đạt tốc độ cực cao.
- **Vật lý tuyến tính hóa (Linearization):** Trong cơ học, dao động con lắc đơn có phương trình $\sin\theta$; khi góc nhỏ ($\theta \approx 0$), thay $\sin\theta \approx \theta$ (số hạng đầu của Taylor) biến ngay bài toán phi tuyến khó giải thành dao động điều hòa chuẩn!
- **Tính tích phân không có nguyên hàm sơ cấp:** Những hàm như $e^{-x^2}$ (hàm mật độ phân phối Chuẩn) không thể lấy nguyên hàm thông thường; muốn tính tích phân xác định, ta khai triển $e^{-x^2}$ thành chuỗi Taylor rồi lấy tích phân từng số hạng đa thức dễ dàng.

Kết nối tiếp mạch tri thức đại học và THPT:
- Ôn lại nền tảng đạo hàm nhiều cấp trong [Đạo hàm & Tối ưu hóa: Leo núi và hệ bánh răng](/math/thpt/derivatives-and-optimization).
- Xem ý nghĩa hình học của số ảo $i$ và phép xoay trong công thức Euler tại [Số phức & Canh bạc của Cardano](/math/thpt/complex-numbers-and-cardano).
- So sánh hai cách phân tách hàm số: dùng đa thức địa phương (Taylor) và dùng sóng tuần hoàn toàn cục tại [Chuỗi & Biến đổi Fourier: Bản giao hưởng sóng Sin](/math/university/fourier-analysis).

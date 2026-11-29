---
title: "Logarit — Phát minh kéo dài tuổi thọ nhà thiên văn (Logarithms)"
subtitle: "Trước khi có máy tính, một lãnh chúa Scotland đã biến những phép nhân 10 chữ số thành phép cộng đơn giản"
description: "Câu chuyện John Napier, Henry Briggs và Leonhard Euler sáng tạo ra logarit — công cụ biến phép nhân chia khổng lồ thành phép cộng trừ, giải phóng khoa học thế kỷ XVII."
level: "thpt"
era: "1614 – 1748"
mathematician: "John Napier, Henry Briggs & Leonhard Euler"
categoryId: "math-thpt-algebra-trig"
difficulty: 2
sortOrder: 1
tags:
  - "logarit"
  - "hàm số mũ"
  - "John Napier"
  - "Henry Briggs"
  - "Leonhard Euler"
  - "lịch sử toán học"
---

:::story Cơn ác mộng của những con số 10 chữ số
Đầu thế kỷ XVII, khi Johannes Kepler miệt mài tính toán quỹ đạo elip của Sao Hỏa từ hàng nghìn quan sát của Tycho Brahe, ông không hề có máy tính bỏ túi hay bảng tính điện tử. Mỗi phép tính xác định vị trí hành tinh đòi hỏi hàng loạt phép nhân, phép chia và khai căn với những con số dài tới tám, mười chữ số. Chỉ một sai sót nhỏ ở chữ số thứ sáu cũng có thể phá hỏng công sức tính tay suốt nhiều ngày liền.

Năm 1614, từ lâu đài Merchiston yên tĩnh tại Edinburgh (Scotland), một lãnh chúa kiêm nhà toán học lập dị tên là **John Napier** công bố cuốn sách *Mirifici Logarithmorum Canonis Descriptio* (*Mô tả quy tắc kỳ diệu của Logarit*). Ý tưởng của ông nghe như phép màu: lập một bảng tra để biến **phép nhân** thành **phép cộng**, **phép chia** thành **phép trừ**, và **lũy thừa** thành **phép nhân đơn giản**. Khi Kepler nhận được bảng logarit của Napier, ông vui sướng đến mức thốt lên rằng nó đã giải phóng các nhà thiên văn khỏi "bùn lầy của những phép tính nặng nhọc". Hơn một thế kỷ sau, nhà toán học Pháp Pierre-Simon Laplace đã viết một câu bất hủ: *"Logarit, bằng cách rút ngắn công sức tính toán, đã nhân đôi tuổi thọ của các nhà thiên văn."*
:::

:::mathematician John Napier | 1550–1617 • Scotland (Lãnh chúa Merchiston)
John Napier xuất thân từ gia đình quý tộc Scotland và từng theo học tại Đại học St Andrews. Dù nổi tiếng với những phát minh nông nghiệp và luận thuyết thần học, niềm đam mê lớn nhất của ông là tìm cách rút gọn các phép tính thiên văn và lượng giác. Ông dành hơn 20 năm tính toán thủ công hàng triệu giá trị để hoàn thiện bảng logarit đầu tiên, đồng thời đặt ra thuật ngữ **logarithm** từ tiếng Hy Lạp *logos* (tỉ lệ) và *arithmos* (con số) — nghĩa đen là "con số chỉ tỉ lệ".
:::

:::timeline Dòng thời gian lịch sử
- **1594** — John Napier bắt đầu nghiên cứu phương pháp chuyển phép nhân các giá trị lượng giác thành phép cộng dựa trên chuyển động của hai điểm tưởng tượng.
- **1614** — Napier xuất bản *Mirifici Logarithmorum Canonis Descriptio* tại Edinburgh, chính thức giới thiệu logarit và bảng tra đầu tiên cho thế giới khoa học.
- **1615–1617** — Giáo sư Henry Briggs từ London vượt đường xa tới Scotland thăm Napier; hai người thống nhất cải tiến logarit về cơ số 10 (logarit thập phân) để $\log_{10}(1) = 0$ và $\log_{10}(10) = 1$.
- **1620** — Nhà chế tác đồng hồ Thụy Sĩ Jost Bürgi công bố độc lập bảng logarit của riêng mình, cho thấy nhu cầu bức thiết của thời đại về công cụ tính nhanh.
- **1624** — Henry Briggs xuất bản *Arithmetica Logarithmica*, cung cấp bảng logarit cơ số 10 chính xác tới 14 chữ số thập phân cho 30.000 số nguyên.
- **1748** — Leonhard Euler trong tác phẩm *Introductio in analysin infinitorum* định nghĩa logarit một cách hiện đại như hàm ngược của hàm số mũ $y = a^x$ và chuẩn hóa hằng số tự nhiên $e$.
:::

## Hiểu bản chất thật đơn giản

Để hiểu phép màu của logarit mà không cần bất kỳ công thức phức tạp nào, hãy đặt hai hàng số song song cạnh nhau:

:::visual log-slide-rule | Thước logarit: nhân thành cộng
Kéo thanh trượt để thấy $a \times b$ biến thành cộng hai đoạn dài $\log a + \log b$, rồi bật chế độ gương để thấy $2^x$ và $\log_2 x$ đối xứng qua đường $y=x$.
:::

| Hàng số cộng (Số mũ $k$) | $0$ | $1$ | $2$ | $3$ | $4$ | $5$ | $6$ | $7$ | $8$ |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Hàng số nhân ($2^k$)** | $1$ | $2$ | $4$ | $8$ | $16$ | $32$ | $64$ | $128$ | $256$ |

Bây giờ, giả sử bạn muốn nhân $16 \times 128$. Thay vì đặt tính nhân, bạn chỉ cần nhìn lên hàng trên:
- Dưới số $16$ là số mũ $4$.
- Dưới số $128$ là số mũ $7$.
- Cộng hai số mũ lại: $4 + 7 = 11$.

Khi kéo bảng dài ra tới $2^{11}$, kết quả tương ứng ở hàng dưới chính là $2048$. Vậy là một **phép nhân ở hàng dưới** đã biến thành một **phép cộng ở hàng trên**!

Nói một cách trực quan nhất: **Logarit là câu hỏi ngược của lũy thừa**. Nếu lũy thừa hỏi: *"Nhân số $2$ với chính nó $5$ lần thì được bao nhiêu?"* ($2^5 = 32$), thì logarit hỏi ngược lại: *"Phải nhân số $2$ với chính nó bao nhiêu lần để thu được $32$?"* Câu trả lời là $\log_2(32) = 5$.

Trong đời sống, bộ não con người cũng cảm nhận thế giới theo thang logarit (Định luật Weber–Fechner). Khi bạn tăng âm lượng từ $10\text{ dB}$ lên $20\text{ dB}$, hoặc động đất tăng từ $5$ độ Richter lên $6$ độ Richter, con số chỉ cộng thêm $1$ hay $10$, nhưng năng lượng thực tế đã nhân lên gấp $10$ lần! Logarit giúp ta nén những đại lượng tăng vọt theo cấp số nhân thành một thước đo tuyến tính vừa mắt.

:::theorem Định nghĩa & Các quy tắc vàng của Logarit
Với cơ số $a > 0, a \neq 1$ và các số dương $x, y > 0$, logarit cơ số $a$ của $x$ được định nghĩa là số thực $k$ sao cho lũy thừa bậc $k$ của $a$ bằng $x$:

$$
\log_a(x) = k \iff a^k = x
$$

Nhờ mối liên hệ hàm ngược với hàm mũ, logarit sở hữu bộ ba quy tắc biến đổi kinh điển cùng công thức đổi cơ số (Change of Base Formula):

$$
\begin{aligned}
\log_a(x \cdot y) &= \log_a(x) + \log_a(y) && \text{(Biến nhân thành cộng)} \\
\log_a\left(\frac{x}{y}\right) &= \log_a(x) - \log_a(y) && \text{(Biến chia thành trừ)} \\
\log_a(x^n) &= n \cdot \log_a(x) && \text{(Hạ lũy thừa thành nhân)} \\
\log_a(b) &= \frac{\ln(b)}{\ln(a)} = \frac{\log_{10}(b)}{\log_{10}(a)} && \text{(Đổi cơ số bất kỳ)}
\end{aligned}
$$

Trong đó, $\ln(x) = \log_e(x)$ là **logarit tự nhiên** (Natural Logarithm) với hằng số Euler $e \approx 2{,}71828$, và $\log_{10}(x)$ là **logarit thập phân** (Common Logarithm).
:::

:::example Ví dụ từng bước: Nhân bằng bảng logarit & Tìm thời gian gửi tiết kiệm
**Phần 1: Làm thử phép nhân theo cách của Henry Briggs.**
Giả sử ta cần tính gần đúng tích $P = 250 \times 4000$ bằng logarit cơ số $10$:
1. Biểu diễn từng thừa số theo lũy thừa của $10$, hoặc lấy logarit thập phân:
   $$\log_{10}(250) \approx 2{,}39794, \qquad \log_{10}(4000) \approx 3{,}60206$$
2. Áp dụng quy tắc biến nhân thành cộng:
   $$\log_{10}(P) = \log_{10}(250) + \log_{10}(4000) \approx 2{,}39794 + 3{,}60206 = 6{,}00000$$
3. Đảo ngược lại bằng lũy thừa cơ số $10$:
   $$P = 10^6 = 1.000.000$$

**Phần 2: Bài toán lãi kép thực tế.**
Bạn gửi $100$ triệu đồng vào ngân hàng với lãi suất $8\%/\text{năm}$ (gộp lãi hàng năm). Hỏi sau ít nhất bao nhiêu năm số tiền tăng gấp đôi lên $200$ triệu đồng?
1. Thiết lập phương trình tăng trưởng sau $t$ năm:
   $$100 \cdot (1 + 0{,}08)^t = 200 \implies (1{,}08)^t = 2$$
2. Lấy logarit tự nhiên (hoặc $\log_{10}$) hai vế để "kéo" ẩn $t$ từ số mũ xuống:
   $$\ln\big((1{,}08)^t\big) = \ln(2) \implies t \cdot \ln(1{,}08) = \ln(2)$$
3. Chia hai vế để tìm $t$:
   $$t = \frac{\ln(2)}{\ln(1{,}08)} \approx \frac{0{,}6931}{0{,}07696} \approx 9{,}01 \text{ năm}$$
Như vậy, sau khoảng $9$ năm, số tiền của bạn sẽ xấp xỉ gấp đôi (đây cũng là nguồn gốc của "quy tắc 72" nổi tiếng trong tài chính: $72 / 8 = 9$).
:::

:::diagram ex-log-compound | Lãi kép 8%/năm: tiền gấp đôi sau khoảng 9 năm
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Dù ngày nay không còn ai phải lật sổ tay tra bảng logarit để nhân hai số lớn, tư duy logarit vẫn là xương sống của khoa học hiện đại:
- **Khoa học máy tính & Thuật toán:** Tìm kiếm nhị phân (Binary Search) trong mảng $1$ tỷ phần tử chỉ cần tối đa $\lceil \log_2(10^9) \rceil = 30$ bước so sánh. Độ phức tạp $O(n \log n)$ là thước đo vàng của các thuật toán sắp xếp hiệu quả.
- **Thang đo tự nhiên & Vật lý:** Độ lớn động đất (Richter), độ ồn âm thanh (Decibel), độ pH trong hóa học ($\text{pH} = -\log_{10}[\text{H}^+]$) và độ sáng biểu kiến của các ngôi sao đều dùng logarit.
- **Trí tuệ nhân tạo & Lý thuyết thông tin:** Hàm mất mát Cross-Entropy và khái niệm Entropy của Claude Shannon dùng $\log_2$ để đo lượng thông tin tính bằng bit.

Để hiểu sâu hơn cách những khái niệm xung quanh cùng phát triển, bạn có thể khám phá thêm:
- Nền tảng phương trình đại số cổ điển trước thời Napier trong [Al-Khwarizmi và sự ra đời của Đại số](/math/thcs/al-khwarizmi-and-algebra).
- Cách Leonhard Euler kết nối hàm mũ $e^x$ và logarit với lượng giác và số ảo trong [Số phức & Phương trình bậc ba bị nguyền rủa](/math/thpt/complex-numbers-and-cardano).
- Vai trò của hàm mũ và logarit trong tốc độ biến thiên tức thời qua [Đạo hàm & Tích phân: Cuộc chiến Newton vs. Leibniz](/math/thpt/calculus-newton-leibniz).
- Ứng dụng của logarit và lý thuyết xác suất trong học máy hiện đại tại [Xác suất & Định lý Bayes: Từ bàn súc sắc đến AI](/math/thpt/probability-pascal-fermat-bayes).

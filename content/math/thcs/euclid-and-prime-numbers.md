---
title: "Số nguyên tố & Chứng minh bất tử của Euclid (Prime Numbers)"
subtitle: "Những viên gạch nguyên tử của toán học và lập luận 4 dòng chứng minh chúng kéo dài mãi đến vô tận"
description: "Khám phá ý nghĩa của số nguyên tố, Định lý cơ bản của số học, Sàng Eratosthenes và phép chứng minh phản chứng kinh điển của Euclid."
level: "thcs"
era: "~300 – 240 TCN"
mathematician: "Euclid & Eratosthenes"
categoryId: "math-thcs-algebra"
difficulty: 1
sortOrder: 1
tags:
  - "số học"
  - "số nguyên tố"
  - "euclid"
  - "eratosthenes"
  - "thcs"
---

:::story Những viên gạch nguyên tử không thể đập vỡ
Nếu hóa học xây dựng mọi phân tử phức tạp từ bảng tuần hoàn các nguyên tố như hydro, oxy hay cacbon, thì toán học cũng sở hữu một "bảng tuần hoàn" kỳ bí của riêng mình: đó là các **số nguyên tố** (*prime numbers*).

Số $12$ có thể bẻ gãy thành $3 \times 4$, rồi $3 \times 2 \times 2$. Số $30$ tách được thành $2 \times 3 \times 5$. Nhưng khi chạm tới $2$, $3$, $5$, $7$, $11$, $13\dots$, ta đụng phải những hạt nhân rắn chắc nhất của dãy số tự nhiên: chúng không thể chia nhỏ hơn được nữa ngoại trừ chia cho $1$ và chính mình.

Khi dãy số lớn dần lên tới hàng triệu, hàng tỷ, các số nguyên tố trở nên thưa thớt dần, xuất hiện thất thường như những ngôi sao rải rác trong đêm tối. Một câu hỏi lớn từng ám ảnh giới học giả Hy Lạp cổ đại: *Liệu có một điểm dừng cuối cùng nào đó — một "số nguyên tố lớn nhất", mà từ đó trở đi mọi con số khổng lồ đều chỉ là tích ghép từ các số cũ?*

Khoảng năm 300 TCN tại thư viện Alexandria, **Euclid** đã giải đáp dứt điểm bí ẩn đó. Không cần kiểm đếm tới vô cực, ông chỉ viết một lập luận ngắn gọn đến mức có thể gói trong bốn dòng chữ — một chứng minh đẹp tựa bài thơ mà hơn hai thiên niên kỷ sau vẫn được giới toán học tôn vinh là kiệt tác bất tử.
:::

:::mathematician Euclid xứ Alexandria | ~325 – ~265 TCN • Hy Lạp cổ đại (Ai Cập)
Gần như toàn bộ cuộc đời cá nhân của Euclid bị che phủ trong màn sương lịch sử, nhưng bộ sách gồm 13 quyển mang tên *Cơ sở* (*Elements*) của ông lại trở thành cuốn sách giáo khoa ảnh hưởng nhất mọi thời đại. Làm việc dưới triều vua Ptolemy I tại Alexandria, Euclid không chỉ tổng hợp hình học phẳng và không gian mà còn dành trọn ba quyển (VII, VIII, IX) để đặt nền tảng cho lý thuyết số: từ thuật toán tìm ước chung lớn nhất cho tới định lý vô hạn số nguyên tố.
:::

:::timeline Dòng thời gian lịch sử
- **~300 TCN** — Euclid công bố chứng minh có vô hạn số nguyên tố trong *Cơ sở*, Quyển IX, Mệnh đề 20.
- **~240 TCN** — **Eratosthenes**, thủ thư trưởng thư viện Alexandria, sáng tạo ra **Sàng Eratosthenes** để lọc nhanh mọi số nguyên tố nhỏ hơn một giới hạn $N$.
- **1742** — Christian Goldbach viết thư cho Leonhard Euler nêu giả thuyết nổi tiếng: mọi số chẵn lớn hơn $2$ đều là tổng của hai số nguyên tố (vẫn chưa được chứng minh tới nay).
- **1801** — Carl Friedrich Gauss phát biểu và chứng minh hoàn chỉnh **Định lý cơ bản của Số học** trong *Disquisitiones Arithmeticae*.
- **1977** — Ba nhà khoa học Rivest, Shamir và Adleman phát minh hệ mã hóa **RSA**, biến bài toán nhân hai số nguyên tố lớn thành lá chắn bảo mật toàn bộ Internet hiện đại.
:::

## Hiểu bản chất thật đơn giản

Một **số nguyên tố** (*prime number*) là số tự nhiên lớn hơn $1$ chỉ có đúng hai ước số dương là $1$ và chính nó (ví dụ: $2, 3, 5, 7, 11, 13, 17\dots$). Những số lớn hơn $1$ có nhiều hơn hai ước được gọi là **hợp số** (*composite numbers*), như $4 = 2 \times 2$ hay $15 = 3 \times 5$. Lưu ý rằng số $1$ không phải số nguyên tố cũng không phải hợp số, vì nếu coi $1$ là số nguyên tố thì cách phân tích một số thành thừa số sẽ không còn duy nhất ($6 = 2 \times 3 = 1 \times 2 \times 3$).

Vậy làm sao Euclid chứng minh rằng số nguyên tố không bao giờ cạn?

Hãy tưởng tượng một danh sách hữu hạn gồm toàn bộ các số nguyên tố mà bạn nghĩ là đã thu thập đủ, chẳng hạn tạm giả sử chỉ có đúng $3$ số nguyên tố là $2, 3, 5$. Bây giờ, bạn làm một phép tinh nghịch: nhân tất cả chúng lại rồi **cộng thêm $1$**:

$$N = (2 \times 3 \times 5) + 1 = 31$$

Số $31$ vừa tạo ra có chia hết cho $2$ không? Không, nó dư $1$! Có chia hết cho $3$ hay $5$ không? Cũng không, đều dư $1$! Vậy số $N$ này chắc chắn có chứa ít nhất một ước nguyên tố hoàn toàn mới chưa từng nằm trong danh sách cũ (trong trường hợp này, chính $31$ là số nguyên tố mới). Dù danh sách ban đầu của bạn có dài hàng tỷ số, phép nhân tất cả lại rồi $+1$ luôn tạo ra một số từ chối chia hết cho mọi số trong danh sách. Vì vậy, **không bao giờ tồn tại một danh sách hữu hạn chứa hết mọi số nguyên tố!**

:::visual eratosthenes-sieve | Sàng Eratosthenes
Bấm "Bước tiếp" hoặc "Chạy" để xem từng bội số bị gạch; để ý sàng dừng khi vượt quá $\sqrt{N}$.
:::

:::theorem Vô hạn số nguyên tố & Định lý cơ bản của Số học
**1. Định lý Euclid (Euclid's Theorem):**
Tập hợp các số nguyên tố là **vô hạn**.
*Chứng minh tóm tắt (bằng phản chứng):* Giả sử chỉ có hữu hạn số nguyên tố $p_1, p_2, \dots, p_n$. Xét số:

$$N = p_1 \cdot p_2 \cdots p_n + 1$$

Vì $N > 1$, theo tính chất chia hết, $N$ phải có ít nhất một ước nguyên tố $q$. Nhưng $N$ chia cho bất kỳ $p_i$ nào trong danh sách đều dư $1$, nên $q$ không thể trùng với bất kỳ $p_i$ nào. Điều này mâu thuẫn với giả sử ban đầu. Vậy có vô hạn số nguyên tố.

**2. Định lý cơ bản của Số học (Fundamental Theorem of Arithmetic):**
Mọi số nguyên $n > 1$ đều có thể biểu diễn dưới dạng tích các thừa số nguyên tố, và biểu diễn này là **duy nhất** nếu không kể thứ tự các thừa số:

$$n = p_1^{a_1} \cdot p_2^{a_2} \cdots p_k^{a_k}$$

**3. Quy tắc kiểm tra nhanh (Trial Division):**
Nếu $n$ là hợp số thì $n$ bắt buộc phải có ít nhất một ước nguyên tố $p \le \sqrt{n}$.
:::

:::example Ví dụ từng bước: Dùng Sàng Eratosthenes và kiểm tra số nguyên tố
**Bài toán:**
1. Tìm tất cả các số nguyên tố từ $1$ đến $30$ bằng phương pháp Sàng Eratosthenes.
2. Kiểm tra xem số $97$ có phải là số nguyên tố hay không.

**Lời giải:**

**Bước 1: Chạy Sàng Eratosthenes từ $2$ đến $30$.**
Viết dãy số từ $2$ đến $30$:
- Bỏ số $1$ (không phải nguyên tố).
- Giữ số nguyên tố đầu tiên là **$2$**, gạch bỏ toàn bộ bội số lớn hơn của $2$: $4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30$.
- Số chưa bị gạch tiếp theo là **$3$**, giữ lại $3$ và gạch bỏ các bội số còn lại của $3$: $9, 15, 21, 27$.
- Số chưa bị gạch tiếp theo là **$5$**, giữ lại $5$ và gạch bỏ bội của $5$ chưa gạch: $25$.
- Vì $7^2 = 49 > 30$, ta có thể **dừng sàng ngay lập tức**! Tất cả những số còn sót lại chưa bị gạch đều chắc chắn là số nguyên tố:

$$2,\ 3,\ 5,\ 7,\ 11,\ 13,\ 17,\ 19,\ 23,\ 29$$

**Bước 2: Kiểm tra số $97$.**
Ta thấy $9^2 = 81 < 97 < 100 = 10^2$, nên $\sqrt{97} \approx 9{,}85$.
Theo quy tắc kiểm tra nhanh, ta chỉ cần thử chia $97$ cho các số nguyên tố nhỏ hơn hoặc bằng $9$, gồm: $2, 3, 5, 7$.
- $97$ là số lẻ $\implies$ không chia hết cho $2$.
- Tổng các chữ số $9 + 7 = 16$ $\implies$ không chia hết cho $3$.
- Chữ số tận cùng là $7$ $\implies$ không chia hết cho $5$.
- $97 = 7 \times 13 + 6$ $\implies$ không chia hết cho $7$.

Không có ước nguyên tố nào $\le \sqrt{97}$, vậy **$97$ là số nguyên tố**.
:::

:::diagram ex-prime-sieve-97 | Kiểm tra 97: √97 ≈ 9,85, chỉ cần thử 2, 3, 5, 7 nên 97 là số nguyên tố.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Từng bị coi là thú vui thuần túy phi thực tế suốt hàng thế kỷ, số nguyên tố ngày nay lại là người gác cổng cho toàn bộ nền kinh tế số. Mỗi khi bạn đăng nhập ngân hàng trực tuyến hay gửi tin nhắn mã hóa, hệ thống bảo mật RSA hoạt động dựa trên một sự bất đối xứng tuyệt đẹp: máy tính có thể nhân hai số nguyên tố dài hàng trăm chữ số trong tích tắc ($N = p \times q$), nhưng việc làm ngược lại — tách $N$ thành $p$ và $q$ — lại đòi hỏi hàng triệu năm tính toán ngay cả với siêu máy tính mạnh nhất. Trong tự nhiên, loài ve sầu *Magicicada* ở Bắc Mỹ cũng tiến hóa vòng đời ngủ dưới lòng đất đúng $13$ hoặc $17$ năm (hai số nguyên tố!) để tránh trùng chu kỳ sinh sản của các loài thiên địch.

Để biến lý thuyết số nguyên tố thành kỹ năng lập trình và giải thuật mạnh mẽ, hãy khám phá tiếp:
- [Sàng Eratosthenes (Sieve of Eratosthenes)](/algo/algebra/prime_sieve) — cài đặt thuật toán lọc hàng triệu số nguyên tố chỉ trong vài mili-giây bằng C++.
- [Kiểm tra số nguyên tố (Primality Check)](/algo/algebra/primality_check) — tối ưu phép kiểm tra từ $O(\sqrt{n})$ đến các thuật toán hiện đại.
- [Thuật toán Euclid tìm ƯCLN (Euclidean Algorithm)](/algo/algebra/euclid) — kiệt tác thuật toán cổ nhất lịch sử loài người từ chính bộ sách *Elements*.
- [Phương trình bậc hai & Sự ra đời của Đại số](/math/thcs/al-khwarizmi-and-algebra) — bước chuyển mình từ số học cụ thể sang tư duy biến số tổng quát.

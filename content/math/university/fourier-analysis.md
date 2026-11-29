---
title: "Chuỗi & Biến đổi Fourier: Bản giao hưởng sóng Sin (Fourier Analysis)"
subtitle: "Ý tưởng táo bạo của một cựu thống đốc Ai Cập dưới thời Napoleon rằng mọi tín hiệu đều là tổng của các nốt nhạc thuần khiết"
description: "Từ bài toán truyền nhiệt của Joseph Fourier đến phép Biến đổi Fourier Nhanh (FFT), khám phá cách phân tích mọi âm thanh, hình ảnh và tín hiệu phức tạp thành hợp âm của các sóng sin."
level: "university"
era: "1807 – 1965"
mathematician: "Joseph Fourier, Dirichlet & Cooley–Tukey"
categoryId: "math-uni-analysis-discrete"
difficulty: 3
sortOrder: 1
tags:
  - "Fourier"
  - "chuỗi Fourier"
  - "biến đổi Fourier"
  - "FFT"
  - "xử lý tín hiệu"
  - "giải tích"
---

:::story Bản thảo bị nghi ngờ của cựu thống đốc Ai Cập
Năm 1807, một viên chức hành chính trung niên tên là Joseph Fourier nộp lên Viện Hàn lâm Khoa học Paris bản thảo công trình *Về sự lan truyền nhiệt trong vật rắn*. Ông vốn không phải giáo sư hàn lâm quen mặt ở Paris: ít năm trước, ông từng theo chân Napoleon Bonaparte viễn chinh sang Ai Cập, làm tổng thư ký Viện Ai Cập và gần như đóng vai trò thống đốc cai quản vùng Hạ Ai Cập, trước khi trở về Pháp làm tỉnh trưởng vùng Isère. Có lẽ chính ám ảnh về cái nóng sa mạc và nỗi sợ cái lạnh cắt da khiến Fourier luôn quấn chặt người trong áo khoác dày và miệt mài nghiên cứu phương trình truyền nhiệt.

Trong bản thảo năm 1807, Fourier đưa ra một tuyên bố khiến các bậc thầy hàng đầu châu Âu ngồi ghế thẩm định — đặc biệt là Joseph-Louis Lagrange — phải lắc đầu kinh ngạc và phản đối gay gắt. Fourier khẳng định: **bất kỳ hàm số nào (kể cả những đường gấp khúc gãy góc hay đứt đoạn) cũng có thể viết thành tổng vô hạn của các sóng sin và cosin trơn tru!** Với Lagrange, việc ghép các đường cong mềm mại vô tận lại mà tạo ra được một góc nhọn hay bước nhảy đột ngột nghe thật phi lý. Bản thảo bị trì hoãn xuất bản suốt nhiều năm. Phải đến năm 1822, cuốn sách kinh điển *Lý thuyết Giải tích về Nhiệt* (*Théorie analytique de la chaleur*) mới ra đời trọn vẹn — mở đầu cho một trong những công cụ quyền năng nhất của toàn bộ lịch sử khoa học và kỹ thuật.
:::

:::mathematician Joseph Fourier | 1768–1830 • Pháp
Mồ côi cha mẹ từ năm lên 9 ở Auxerre, Fourier suýt nữa bị đưa lên máy chém thời Cách mạng Pháp vì bảo vệ các nạn nhân của thời kỳ Khủng bố, và chỉ thoát nạn nhờ cái chết của Robespierre năm 1794. Sau khi trở thành cố vấn khoa học của Napoleon ở Ai Cập, ông vừa điều hành hành chính ở Grenoble vừa khai sinh ra phương pháp chuỗi lượng giác mang tên mình. Ngoài toán học, vào năm 1824, Fourier còn là người đầu tiên mô tả hiện tượng giữ nhiệt của khí quyển Trái Đất — thứ ngày nay chúng ta gọi là **hiệu ứng nhà kính (greenhouse effect)**.
:::

:::timeline Dòng thời gian lịch sử
- **1807** — Joseph Fourier trình bày ý tưởng phân tích hàm tùy ý thành tổng chuỗi lượng giác để giải phương trình truyền nhiệt tại Viện Hàn lâm Pháp.
- **1822** — Fourier xuất bản kiệt tác *Théorie analytique de la chaleur*, mở rộng chuỗi tuần hoàn sang **Biến đổi Fourier (Fourier Transform)** cho hàm không tuần hoàn.
- **1829** — Peter Gustav Lejeune Dirichlet chứng minh điều kiện hội tụ chặt chẽ đầu tiên cho chuỗi Fourier, giải tỏa hoài nghi kéo dài hơn hai thập kỷ của Lagrange.
- **1889–1907** — Henri Lebesgue phát triển tích phân Lebesgue và đặt nền tảng lý thuyết không gian Hilbert $L^2$, giúp giải tích Fourier trở nên hoàn chỉnh tuyệt đối.
- **1965** — James Cooley và John Tukey công bố thuật toán **Biến đổi Fourier Nhanh (Fast Fourier Transform – FFT)**, giảm độ phức tạp tính toán từ $O(N^2)$ xuống $O(N \log N)$ và kích nổ kỷ nguyên xử lý tín hiệu số.
:::

## Hiểu bản chất thật đơn giản

Hãy tưởng tượng bạn đang ngồi nghe một dàn nhạc giao hưởng chơi cùng lúc nốt Đô của đàn piano, nốt Mi của violin và nốt Son của sáo trúc. Thứ lọt vào màng nhĩ của bạn không phải ba sợi dây tách biệt, mà chỉ là **một đường cong áp suất không khí duy nhất** rung động lên xuống theo thời gian. Thế nhưng, não bộ và đôi tai của bạn vẫn nghe rõ ràng có ba nhạc cụ đang ngân vang cùng lúc! Làm thế nào để từ một cốc sinh tố đã xay nhuyễn, ta tách ngược lại được đúng bao nhiêu gam dâu tây, chuối và sữa tươi?

Đó chính xác là phép màu của **Phân tích Fourier (Fourier Analysis)**.
- **Chuỗi Fourier (Fourier Series)** nói rằng: mọi tín hiệu lặp lại theo chu kỳ (như một nốt nhạc ngân dài, hay một sóng vuông trong mạch điện tử) đều là một "hợp âm" được cộng lại từ một nốt cơ bản và các họa âm (harmonics) có tần số gấp $2, 3, 4, \dots$ lần.
- **Biến đổi Fourier (Fourier Transform)** mở rộng ý tưởng đó cho *mọi* tín hiệu không tuần hoàn (một đoạn giọng nói, một bức ảnh, một tín hiệu Wi-Fi): thay vì nhìn tín hiệu theo **miền thời gian (time domain)** — tức tại giây thứ $t$ biên độ bằng bao nhiêu — ta chuyển sang nhìn nó trong **miền tần số (frequency domain)** — tức bức tranh cho thấy có bao nhiêu năng lượng ở tần số 100 Hz, 440 Hz, hay 2000 Hz.

Bí mật toán học đứng sau khả năng "lọc riêng từng nốt nhạc" này đẹp đến ngỡ ngàng: đó là **tính trực giao (orthogonality)** của các hàm sin và cosin. Khi bạn lấy một tín hiệu hỗn hợp nhân với sóng thử ở tần số $f$ rồi lấy trung bình (tích phân) trên một chu kỳ, mọi thành phần ở tần số *khác* $f$ sẽ tự triệt tiêu về $0$ vì chúng đẩy lên và kéo xuống cân bằng nhau; duy chỉ có thành phần đúng tần số $f$ mới cộng hưởng và hiện hình nguyên vẹn!

:::visual fourier-epicycles-wave | Vòng tròn xoay dựng sóng vuông
Kéo thanh số hài để thêm các vòng tròn xoay; càng nhiều sóng sin, sóng vuông càng sắc cạnh. Bấm Chạy để xem chuyển động.
:::

:::theorem Chuỗi Fourier và Biến đổi Fourier
Cho một hàm số tuần hoàn $f(x)$ với chu kỳ $2\pi$ thỏa mãn các điều kiện Dirichlet. Hàm $f(x)$ có thể khai triển thành **Chuỗi Fourier (Fourier Series)**:

$$f(x) = \frac{a_0}{2} + \sum_{n=1}^{\infty} \Big( a_n \cos(nx) + b_n \sin(nx) \Big)$$

trong đó các hệ số biên độ được trích xuất nhờ tính trực giao của $\sin$ và $\cos$:

$$a_n = \frac{1}{\pi} \int_{-\pi}^{\pi} f(x)\cos(nx)\,dx, \qquad b_n = \frac{1}{\pi} \int_{-\pi}^{\pi} f(x)\sin(nx)\,dx$$

Khi chu kỳ tiến ra vô cực, tổng rời rạc trở thành tích phân liên tục — ta thu được **Biến đổi Fourier (Fourier Transform)** viết gọn bằng công thức Euler $e^{-i\omega t} = \cos(\omega t) - i\sin(\omega t)$:

$$\hat{f}(\omega) = \int_{-\infty}^{\infty} f(t)\,e^{-i\omega t}\,dt, \qquad f(t) = \frac{1}{2\pi}\int_{-\infty}^{\infty} \hat{f}(\omega)\,e^{i\omega t}\,d\omega$$

Cặp công thức này cho phép ta đi qua lại không mất thông tin giữa **miền thời gian** $f(t)$ và **miền tần số** $\hat{f}(\omega)$.
:::

:::example Dựng sóng vuông sắc cạnh từ các sóng sin trơn mượt
Lagrange từng không tin các sóng sin tròn trịa có thể tạo ra góc vuông sắc cạnh. Hãy cùng kiểm chứng điều kỳ diệu này với hàm **sóng vuông (square wave)** tuần hoàn chu kỳ $2\pi$, xác định trên khoảng $(-\pi, \pi)$ như sau:

$$f(x) = \begin{cases} -1 & \text{nếu } -\pi < x < 0 \\ 1 & \text{nếu } 0 < x < \pi \end{cases}$$

**Bước 1: Dùng tính chẵn lẻ để rút gọn hệ số.**

Quan sát thấy $f(-x) = -f(x)$, nên $f(x)$ là **hàm lẻ (odd function)**. Trong khi đó $\cos(nx)$ là hàm chẵn, nên tích $f(x)\cos(nx)$ là hàm lẻ. Tích phân của một hàm lẻ trên đoạn đối xứng $[-\pi, \pi]$ luôn bằng $0$:

$$a_0 = 0 \quad \text{và} \quad a_n = 0 \quad (\forall n \ge 1)$$

**Bước 2: Tính các hệ số $b_n$ của thành phần $\sin(nx)$.**

Vì $f(x)\sin(nx)$ là hàm chẵn, ta nhân đôi tích phân trên nửa đoạn $[0, \pi]$ nơi $f(x) = 1$:

$$b_n = \frac{1}{\pi} \int_{-\pi}^{\pi} f(x)\sin(nx)\,dx = \frac{2}{\pi} \int_{0}^{\pi} 1 \cdot \sin(nx)\,dx$$

Lấy nguyên hàm của $\sin(nx)$ là $-\frac{\cos(nx)}{n}$:

$$b_n = \frac{2}{\pi} \left[ -\frac{\cos(nx)}{n} \right]_{0}^{\pi} = \frac{2}{n\pi}\big(1 - \cos(n\pi)\big) = \frac{2\big(1 - (-1)^n\big)}{n\pi}$$

**Bước 3: Đọc kết quả "hợp âm".**
- Nếu $n$ chẵn ($n = 2, 4, 6, \dots$), $(-1)^n = 1 \implies b_n = 0$.
- Nếu $n$ lẻ ($n = 1, 3, 5, \dots$), $(-1)^n = -1 \implies b_n = \frac{4}{n\pi}$.

Vậy sóng vuông gãy góc chính là tổng của toàn các sóng sin bậc lẻ giảm dần biên độ:

$$f(x) = \frac{4}{\pi}\left( \sin x + \frac{\sin 3x}{3} + \frac{\sin 5x}{5} + \frac{\sin 7x}{7} + \cdots \right)$$

Thử thay $x = \frac{\pi}{2}$ (nơi $f(\pi/2) = 1$) vào chuỗi trên, ta bất ngờ thu được công thức Leibniz huyền thoại tính số $\pi$:

$$\frac{\pi}{4} = 1 - \frac{1}{3} + \frac{1}{5} - \frac{1}{7} + \cdots$$
:::

:::diagram ex-fourier-harmonics | Sóng vuông là tổng các sóng sin bậc lẻ với biên độ 4/(nπ).
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Nếu phải chọn một thuật toán toán học chạy nhiều lần nhất mỗi giây trên hành tinh, ứng cử viên số một chắc chắn là **Biến đổi Fourier Nhanh (FFT)**:

- **Nén âm thanh & hình ảnh (MP3, JPEG):** Tai người không nghe được các tần số quá cao hoặc quá yếu; phép biến đổi tương tự Fourier giúp vứt bỏ những tần số thừa mà tai không cảm nhận được, nén kích thước tệp nhạc xuống gấp 10 lần.
- **Viễn thông 5G, Wi-Fi & Chẩn đoán y khoa (MRI):** Máy chụp cộng hưởng từ MRI thu thập tín hiệu sóng vô tuyến trực tiếp trong *miền tần số* (không gian $k$) rồi dùng Biến đổi Fourier ngược 2D/3D để tái dựng hình ảnh lát cắt não bộ sắc nét.
- **Nhân đa thức siêu tốc trong Tin học:** Nhân hai đa thức bậc $N$ (hoặc hai số nguyên có hàng triệu chữ số) theo cách thông thường mất thời gian $O(N^2)$, nhưng nhờ chuyển sang miền tần số bằng FFT, nhân từng điểm rồi biến đổi ngược, độ phức tạp giảm ngoạn mục xuống còn $O(N \log N)$.

Hãy tiếp tục hành trình với các bài viết liên kết trực tiếp đến Fourier trong kho tri thức:
- [Thuật toán FFT — Biến đổi Fourier Nhanh](/algo/algebra/fft-test) — hướng dẫn chi tiết cách cài đặt C++ chia để trị cho Biến đổi Fourier Rời rạc trên $N$ điểm.
- [Số phức & Canh bạc của Cardano](/math/thpt/complex-numbers-and-cardano) — lý do số ảo $i$ và công thức Euler $e^{i\omega t}$ biến các công thức lượng giác cồng kềnh thành phép xoay vòng tròn cực kỳ thanh thoát.
- [Phép tính Vi tích phân Newton–Leibniz](/math/thpt/calculus-newton-leibniz) — nền tảng tích phân giúp định nghĩa tích vô hướng và tính trực giao của các hàm sóng.

---
title: "Định lý Giới hạn Trung tâm & Đường cong hình chuông (Central Limit Theorem)"
subtitle: "Tại sao sự hỗn loạn của hàng nghìn biến ngẫu nhiên lại tự xếp hàng thành một đường cong cân đối kỳ lạ?"
description: "Từ sòng bài London của Abraham de Moivre đến máy Galton và chứng minh của Laplace — khám phá định lý quyền năng nhất thống kê học: Định lý Giới hạn Trung tâm."
level: "university"
era: "1733 – 1920"
mathematician: "Abraham de Moivre, Laplace, Gauss & George Pólya"
categoryId: "math-uni-analysis-discrete"
difficulty: 3
sortOrder: 3
tags:
  - "xác suất thống kê"
  - "định lý giới hạn trung tâm"
  - "phân phối chuẩn"
  - "đường cong hình chuông"
  - "Gauss"
  - "Laplace"
---

:::story Cỗ máy bi rơi và "Quy luật tối cao của sự vô lý"
Cuối thế kỷ XIX, nhà bác học người Anh Francis Galton chế tạo một món đồ chơi bằng gỗ trông giống chiếc đồng hồ cát khổng lồ mang tên *Quincunx* (ngày nay gọi là **Bảng Galton**). Hàng trăm viên bi nhỏ được thả từ một cái phễu trên đỉnh, rơi tự do qua hàng chục tầng đinh ghim xếp so le. Mỗi khi chạm một chiếc đinh, viên bi nảy sang trái hoặc sang phải hoàn toàn ngẫu nhiên như tung đồng xu. Thoạt nhìn, đường đi của từng viên bi hỗn loạn không thể đoán trước. Thế nhưng khi hàng trăm viên bi rơi xuống các ngăn chứa bên dưới, một cảnh tượng kỳ diệu xuất hiện: chúng không xếp thành đống lộn xộn mà tự động dâng cao ở giữa, thoải dần sang hai bên, tạo nên **đường cong hình chuông (bell curve)** cân đối hoàn hảo đến rợn người!

Chứng kiến phép màu trật tự mọc lên từ hỗn loạn ấy, Galton thốt lên rằng nếu người Hy Lạp cổ đại biết tới đường cong này, hẳn họ đã tôn thờ nó như một vị thần — ông gọi đó là *"quy luật tối cao của sự vô lý"* (*supreme law of Unreason*). Thực ra, cỗ máy của Galton chỉ là minh họa trực quan cho viên ngọc quý giá nhất của lý thuyết xác suất: **Định lý Giới hạn Trung tâm (Central Limit Theorem – CLT)**, định lý được **Abraham de Moivre** phát hiện manh nha từ năm 1733 khi tính toán các ván cược tung đồng xu tại các quán cà phê ở London, trước khi **Laplace** và **Gauss** nâng tầm thành quy luật phổ quát của tự nhiên.
:::

:::mathematician Abraham de Moivre | 1667–1754 • Pháp / Anh
Sinh ra trong một gia đình Tin Lành tại Pháp, Abraham de Moivre buộc phải chạy sang London tị nạn tôn giáo khi mới 21 tuổi. Dù là bạn thân của Isaac Newton và thành viên Hội Hoàng gia London, ông không bao giờ kiếm được một chân giáo sư đại học vì gốc gác ngoại quốc, mà phải mưu sinh bằng nghề dạy kèm và tư vấn xác suất cho các tay chơi cờ bạc tại quán cà phê Slaughter's. Chính từ những phép tính nhị thức $(a + b)^n$ khô khan để giúp khách tính tỷ lệ thắng cược, năm 1733 ông đã vô tình chạm tay vào phương trình đường cong hình chuông $e^{-x^2/2}$ lần đầu tiên trong lịch sử.
:::

:::timeline Dòng thời gian lịch sử
- **1733** — Abraham de Moivre công bố tiểu luận tiếng Latinh chứng minh phân phối nhị thức của phép tung đồng xu tiến dần về đường cong hình chuông khi số lần tung tăng lên vô hạn.
- **1809** — Carl Friedrich Gauss suy dẫn hàm mật độ **phân phối chuẩn (Normal / Gaussian distribution)** khi phân tích sai số đo đạc quỹ đạo thiên thể theo phương pháp bình phương tối thiểu.
- **1810–1812** — Pierre-Simon Laplace tổng quát hóa khám phá của de Moivre cho *tổng của nhiều biến ngẫu nhiên bất kỳ*, đưa ra phiên bản tổng quát đầu tiên của Định lý Giới hạn Trung tâm.
- **1889** — Francis Galton phổ biến Bảng Galton (*Quincunx*), minh họa trực quan sự hội tụ về phân phối chuẩn từ các bước nhảy ngẫu nhiên liên tiếp.
- **1901** — Nhà toán học Nga Aleksandr Lyapunov đưa ra chứng minh chặt chẽ hiện đại của định lý bằng phương pháp hàm đặc trưng (biến đổi Fourier).
- **1920** — George Pólya đặt tên chính thức là **"Định lý Giới hạn Trung tâm"** (*Zentraler Grenzwertsatz*) vì vai trò trung tâm của nó trong toàn bộ lý thuyết xác suất.
:::

## Hiểu bản chất thật đơn giản

Hãy thử một thí nghiệm tưởng tượng. Bạn cầm một con xúc xắc cân đối $6$ mặt. Nếu chỉ tung $1$ lần, xác suất ra các mặt $1, 2, 3, 4, 5, 6$ là **bằng nhau hoàn toàn** ($\frac{1}{6}$ mỗi mặt). Biểu đồ phân phối của nó phẳng lì như một hình chữ nhật — chẳng hề có bóng dáng gì của hình chuông!

Nhưng bây giờ, hãy tung cùng lúc $2$ viên xúc xắc rồi lấy điểm trung bình, sau đó tăng lên $10$ viên, rồi $100$ viên. Điều gì sẽ xảy ra?
- Để điểm trung bình của $100$ viên xúc xắc rơi sát mức cực đại $6.0$, *gần như toàn bộ* $100$ viên phải đồng loạt ra mặt $6$ — xác suất xảy ra chuyện này bé đến mức gần như bằng $0$.
- Ngược lại, có vô số cách để các mặt lớn ($5, 6$) và các mặt nhỏ ($1, 2$) **bù trừ cho nhau**, khiến giá trị trung bình tụ tập dày đặc xung quanh mức kỳ vọng $3.5$.

Đó chính là trái tim của **Định lý Giới hạn Trung tâm**: bất kể phân phối gốc của từng yếu tố đơn lẻ có hình dạng kỳ quái ra sao — phẳng lì như xúc xắc, lệch hẳn về một phía như thời gian chờ xe buýt, hay rời rạc chỉ có $0$ và $1$ như tung đồng xu — chỉ cần bạn **cộng hoặc lấy trung bình đủ nhiều yếu tố độc lập lại với nhau**, tổng hợp đó sẽ luôn "quên mất" hình dáng gốc ban đầu để tự uốn mình thành **đường cong phân phối chuẩn hình chuông**!

Và kỳ diệu hơn nữa, khi bạn gom $n$ mẫu lại để lấy trung bình, sự dao động (độ lệch chuẩn) không đứng yên mà **thu hẹp lại theo tỷ lệ $\frac{1}{\sqrt{n}}$**. Đây là lý do vì sao các hãng thăm dò dư luận chỉ cần khảo sát khoảng $1\,000$ cử tri ngẫu nhiên là đã có thể dự đoán kết quả bầu cử của hàng chục triệu người với sai số chỉ quanh mức $\pm 3\%$.

:::visual clt-galton-simulator | Máy Galton và Định lý Giới hạn Trung tâm
Chọn loại phân phối, tăng n rồi bấm +1, +100 hoặc Tự động để xem biểu đồ cột tiến dần về đường cong chuông.
:::

:::theorem Định lý Giới hạn Trung tâm & Phân phối Chuẩn
Cho dãy các biến ngẫu nhiên độc lập và có cùng phân phối (i.i.d.) $X_1, X_2, \dots, X_n$ với kỳ vọng (mean) $\mu = \mathbb{E}[X_i]$ và phương sai (variance) hữu hạn $\sigma^2 = \operatorname{Var}(X_i) > 0$. Đặt $\bar{X}_n = \frac{1}{n}\sum_{i=1}^{n} X_i$ là giá trị trung bình mẫu.

Khi $n \to \infty$, biến ngẫu nhiên chuẩn hóa ($Z$-score):

$$Z_n = \frac{\bar{X}_n - \mu}{\sigma / \sqrt{n}} = \frac{\sum_{i=1}^n X_i - n\mu}{\sigma\sqrt{n}}$$

sẽ hội tụ theo phân phối về **Phân phối Chuẩn tắc (Standard Normal Distribution)** $\mathcal{N}(0, 1)$, có hàm mật độ xác suất (probability density function) hình chuông nổi tiếng:

$$\varphi(z) = \frac{1}{\sqrt{2\pi}} e^{-z^2 / 2}$$

Với phân phối chuẩn bất kỳ $\mathcal{N}(\mu, \sigma^2)$, quy tắc thực nghiệm **68 – 95 – 99.7** cho biết:
- Khoảng **$68.27\%$** dữ liệu nằm trong đoạn $[\mu - \sigma,\; \mu + \sigma]$.
- Khoảng **$95.45\%$** dữ liệu nằm trong đoạn $[\mu - 2\sigma,\; \mu + 2\sigma]$.
- Khoảng **$99.73\%$** dữ liệu nằm trong đoạn $[\mu - 3\sigma,\; \mu + 3\sigma]$.
:::

:::example Thử thách 100 lần tung đồng xu: Khi nào bị nghi "đồng xu gian lận"?
Giả sử bạn tung một đồng xu công bằng $n = 100$ lần độc lập và thu được tới **$60$ lần mặt ngửa** (tỷ lệ mẫu $\bar{X}_{100} = 0.60$). Kết quả này là bình thường hay đáng nghi? Hãy dùng Định lý Giới hạn Trung tâm để tính xác suất!

**Bước 1: Xác định kỳ vọng và độ lệch chuẩn của một lần tung.**

Gọi $X_i = 1$ nếu lần thứ $i$ ra mặt ngửa và $X_i = 0$ nếu ra mặt sấp (mỗi kết quả có xác suất $0.5$):
- Kỳ vọng: $\mu = 1 \cdot 0.5 + 0 \cdot 0.5 = 0.5$.
- Phương sai: $\sigma^2 = p(1 - p) = 0.5 \cdot (1 - 0.5) = 0.25 \implies \sigma = \sqrt{0.25} = 0.5$.

**Bước 2: Áp dụng Định lý Giới hạn Trung tâm cho $n = 100$.**

Trung bình mẫu $\bar{X}_{100}$ xấp xỉ phân phối chuẩn với tâm $\mu = 0.5$ và sai số chuẩn (standard error):

$$\sigma_{\bar{X}} = \frac{\sigma}{\sqrt{n}} = \frac{0.5}{\sqrt{100}} = \frac{0.5}{10} = 0.05$$

**Bước 3: Chuẩn hóa sang $Z$-score và kết luận.**

Tính độ lệch của $\bar{X}_{100} = 0.60$ tính theo đơn vị sai số chuẩn:

$$Z = \frac{0.60 - 0.50}{0.05} = \frac{0.10}{0.05} = 2.00$$

Theo quy tắc **68 – 95 – 99.7**, khoảng $95.45\%$ kết quả nằm trong $[-2, +2]$, nghĩa là phần đuôi nằm ngoài khoảng đó chỉ chiếm $100\% - 95.45\% = 4.55\%$. Vì đường cong hình chuông đối xứng hai bên, xác suất để $Z \ge 2$ (thu được từ $60$ mặt ngửa trở lên) chỉ là một nửa phần đuôi đó:

$$P(\bar{X}_{100} \ge 0.60) \approx \frac{4.55\%}{2} \approx 2.28\%$$

*(Nếu áp dụng thêm hiệu chỉnh liên tục tại ranh giới $59.5$ lần ngửa, $Z = \frac{59.5 - 50}{5} = 1.9$, cho xác suất xấp xỉ $2.87\%$ — cực kỳ sát với giá trị nhị thức chính xác $2.84\%$ mà không cần tính tổng tổ hợp $\binom{100}{60} + \dots + \binom{100}{100}$!)* Như vậy, xác suất chỉ chưa tới $3\%$ — đủ nhỏ để người chơi tinh ý bắt đầu đặt dấu hỏi về độ công bằng của đồng xu.
:::

:::diagram ex-clt-coin-zscore | 100 lần tung đồng xu: Z = (60 − 50)/5 = 2, xác suất ≥ 60 mặt ngửa chỉ khoảng 2,28%.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Không quá lời khi nói rằng Định lý Giới hạn Trung tâm là trụ cột của toàn bộ khoa học thực nghiệm hiện đại:

- **Kiểm định giả thuyết & Thử nghiệm A/B (A/B Testing):** Khi một công ty công nghệ muốn biết nút bấm màu xanh có tăng tỷ lệ click hơn nút màu đỏ hay không, hoặc khi bác sĩ thử nghiệm vắc-xin mới trên một nhóm tình nguyện viên, họ tính $Z$-score và giá trị $p$-value trực tiếp nhờ giả định phân phối chuẩn của trung bình mẫu do CLT bảo đảm.
- **Khoa học dữ liệu, AI & Khởi tạo trọng số:** Sai số đo đạc cảm biến, nhiễu trắng trong truyền thông, hay cách khởi tạo trọng số ban đầu trong mạng nơ-ron sâu (như Xavier / He initialization) đều thiết kế dựa trên phân phối chuẩn để tổng các tín hiệu đầu vào không bị bùng nổ hoặc triệt tiêu.
- **Quản trị rủi ro tài chính (và cảnh báo giới hạn):** Mô hình định giá quyền chọn Black–Scholes giả định biến động giá cổ phiếu tuân theo phân phối chuẩn logarit. Tuy nhiên, các nhà đầu tư cũng học được bài học đắt giá từ những cuộc khủng hoảng tài chính ("Thiên nga đen"): khi các biến cố thị trường *không độc lập* hoặc có phương sai vô hạn (đuôi nặng — heavy tails), giả định của CLT bị phá vỡ!

Để đào sâu hơn vào xác suất và công cụ giải tích đứng sau đường cong hình chuông, hãy xem tiếp:
- [Xác suất & Canh bạc của Pascal–Fermat–Bayes](/math/thpt/probability-pascal-fermat-bayes) — khởi nguồn của lý thuyết xác suất từ bài toán chia tiền cược dang dở trước khi de Moivre tìm ra đường cong hình chuông.
- [Phép tính Vi tích phân Newton–Leibniz](/math/thpt/calculus-newton-leibniz) — công cụ tích phân diện tích dưới đường cong $e^{-z^2/2}$ để tính xác suất.
- [Chuỗi & Biến đổi Fourier](/math/university/fourier-analysis) — bí mật đằng sau chứng minh hiện đại của Định lý Giới hạn Trung tâm: biến đổi Fourier của một phân phối xác suất chính là **hàm đặc trưng**, biến phép cộng biến ngẫu nhiên phức tạp thành phép nhân cực kỳ đơn giản!

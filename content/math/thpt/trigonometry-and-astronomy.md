---
title: "Lượng giác: Từ bản đồ bầu trời đến sóng âm (Trigonometry)"
subtitle: "Những nhà thiên văn cổ đại nhìn lên các vì sao, kẻ một bảng dây cung, và vô tình tạo ra công cụ mô tả mọi dao động"
description: "Hành trình kỳ thú của lượng giác từ bảng dây cung của Hipparchus và Ptolemy, nửa dây cung của Aryabhata tới ngôn ngữ mô tả sóng âm, ánh sáng và đồ họa 3D."
level: "thpt"
era: "~140 TCN – XVI"
mathematician: "Hipparchus, Aryabhata & Ptolemy"
categoryId: "math-thpt-algebra-trig"
difficulty: 2
sortOrder: 2
tags:
  - "lượng giác"
  - "sin và cos"
  - "thiên văn học"
  - "Hipparchus"
  - "Aryabhata"
  - "Ptolemy"
---

:::story Chiếc thước đo bầu trời của người cổ đại
Hơn hai nghìn năm trước, trên hòn đảo Rhodes đầy nắng ở Địa Trung Hải, nhà thiên văn học Hy Lạp **Hipparchus** ngẩng đầu nhìn bầu trời đêm và đối mặt với một bài toán hóc búa: làm sao dự đoán chính xác ngày giờ xảy ra nhật thực và nguyệt thực? Bầu trời hiện lên như một mái vòm khổng lồ, nơi khoảng cách giữa hai ngôi sao không thể đo bằng thước mét, mà chỉ có thể đo bằng **góc nhìn**.

Để chuyển đổi từ góc quan sát sang khoảng cách thẳng trên vòng tròn thiên cầu, Hipparchus cần một cuốn từ điển dịch giữa **góc** và **độ dài**. Khoảng năm 140 TCN, ông tạo ra "bảng dây cung" (Table of Chords) đầu tiên trong lịch sử: với mỗi góc ở tâm đường tròn, độ dài dây cung chắn góc đó là bao nhiêu? Hai thế kỷ rưỡi sau, **Claudius Ptolemy** tại Alexandria hoàn thiện bảng dây cung này trong bộ đại bách khoa *Almagest*. Nhưng phải đến khi các nhà toán học Ấn Độ — tiêu biểu là **Aryabhata** — cắt đôi dây cung ấy để chỉ lấy một nửa, khái niệm **Sin** hiện đại mới thực sự chào đời, và cũng mở ra cả một kỷ nguyên mô tả mọi chuyển động tuần hoàn trong vũ trụ.
:::

:::mathematician Hipparchus & Aryabhata | ~190–120 TCN (Hy Lạp) • 476–550 SCN (Ấn Độ)
**Hipparchus xứ Nicaea** được mệnh danh là "cha đẻ của lượng giác" và là một trong những nhà thiên văn quan sát vĩ đại nhất thời cổ đại; ông phát hiện ra sự tiến động của các điểm phân và lập danh mục hơn 850 ngôi sao. Năm thế kỷ sau, **Aryabhata** (sinh tại Kusumapura, Ấn Độ) viết bộ *Aryabhatiya* lúc mới 23 tuổi, đưa ra khái niệm *ardha-jya* (nửa dây cung) — tiền thân trực tiếp của hàm $\sin$ ngày nay — và tính số $\pi \approx 3{,}1416$.
:::

:::timeline Dòng thời gian lịch sử
- **~140 TCN** — Hipparchus biên soạn bảng dây cung đầu tiên chia đường tròn thành $360^\circ$, giúp tính toán tam giác cầu trong thiên văn học.
- **~150 SCN** — Claudius Ptolemy hoàn thành bộ *Almagest* với bảng dây cung chi tiết từng $0{,}5^\circ$ và chứng minh Định lý Ptolemy (nền tảng của công thức cộng góc).
- **499** — Aryabhata công bố tác phẩm *Aryabhatiya*, chuyển từ dây cung sang "nửa dây cung" (*jya* — tiền thân của $\sin$) và "dây cung ngược" (*koti-jya* — tiền thân của $\cos$).
- **Thế kỷ IX–XII** — Các học giả Ả Rập như Al-Battani phát triển đầy đủ sáu hàm lượng giác; khi dịch sang tiếng Latinh, từ *jiba* bị đọc nhầm thành *jaib* ("vịnh/nếp gấp áo") và dịch thành *sinus* (chính là chữ **sine**).
- **1595** — Nhà toán học Đức Bartholomaeus Pitiscus lần đầu đặt tên môn học này là *Trigonometria* (từ tiếng Hy Lạp: đo lường tam giác).
- **Thế kỷ XVIII** — Leonhard Euler thống nhất các hàm lượng giác thành hàm số của góc đo bằng radian trên đường tròn đơn vị và liên hệ chúng với số phức.
:::

## Hiểu bản chất thật đơn giản

Nhiều học sinh khi mới học lượng giác thường bị ngợp bởi hàng chục công thức $\sin, \cos, \tan$ rời rạc. Thực chất, toàn bộ lượng giác đều bắt nguồn từ một hình ảnh duy nhất cực kỳ sống động: **một điểm chạy vòng quanh chiếc bánh xe có bán kính bằng $1$** (gọi là *đường tròn đơn vị* — Unit Circle).

:::visual unit-circle-wave | Đường tròn đơn vị mở ra thành sóng
Kéo điểm trên đường tròn hoặc bấm chạy để xem độ cao $\sin\theta$ và độ lệch $\cos\theta$ được trải thành sóng.
:::

Hãy tưởng tượng bạn gắn một chiếc đèn LED lên vành một bánh xe đu quay khổng lồ có tâm ở gốc tọa độ $(0, 0)$ và bán kính $R = 1$. Khi bánh xe quay một góc $\theta$ tính từ trục ngang bên phải (ngược chiều kim đồng hồ):
- **$\cos(\theta)$** đơn giản là **độ lệch sang ngang** (tọa độ $x$ — cái bóng của đèn LED chiếu thẳng xuống mặt đất).
- **$\sin(\theta)$** đơn giản là **độ cao thẳng đứng** (tọa độ $y$ — vị trí cao thấp của đèn LED so với mặt đất).

Chỉ từ hình ảnh chiếc đèn LED này, hai bí mật đẹp nhất của lượng giác lập tức hiện ra:
1. Vì đèn LED luôn nằm trên đường tròn bán kính $1$, theo Định lý Pythagoras, khoảng cách tới tâm luôn thỏa mãn $x^2 + y^2 = 1^2$, tức là $\cos^2\theta + \sin^2\theta = 1$.
2. Nếu bánh xe quay đều và bạn vẽ lại độ cao $y = \sin(\theta)$ theo thời gian trên một cuộn giấy trượt sang phải, đầu bút sẽ vẽ nên một **đường sóng uốn lượn mềm mại** (hình sin). Đó chính là lý do lượng giác — dù sinh ra để đo các ngôi sao tĩnh lặng — lại trở thành ngôn ngữ tự nhiên để mô tả dao động lò xo, sóng âm thanh, dòng điện xoay chiều và sóng ánh sáng!

Tại sao từ *sin* lại mang tên kỳ lạ như vậy? Khi Aryabhata gọi nửa dây cung là *jya* (dây cung tên), các học giả Ả Rập phiên âm thành *jiba*. Vì chữ viết Ả Rập thường lược bỏ nguyên âm, chỉ còn hai phụ âm *j-b*. Sang thế kỷ XII, các dịch giả châu Âu đọc nhầm *j-b* thành *jaib* (nghĩa là "hốc, nếp gấp áo ngực") và dịch sang tiếng Latinh là *sinus*. Một lỗi dịch thuật lịch sử đã tạo nên tên gọi nổi tiếng nhất của toán học phổ thông!

:::theorem Đường tròn đơn vị, Định lý Cosin & Công thức cộng góc
Trên đường tròn đơn vị tâm $O(0,0)$ bán kính $1$, điểm $M(\cos\theta, \sin\theta)$ ứng với góc lượng giác $\theta$ luôn thỏa mãn **đồng nhất thức Pythagoras**:

$$
\sin^2\theta + \cos^2\theta = 1, \qquad \tan\theta = \frac{\sin\theta}{\cos\theta} \quad (\cos\theta \neq 0)
$$

Với một tam giác bất kỳ có ba cạnh $a, b, c$ và góc $C$ đối diện cạnh $c$, **Định lý Cosin** (Law of Cosines) tổng quát hóa Định lý Pythagoras cho mọi tam giác:

$$
c^2 = a^2 + b^2 - 2ab\cos C
$$

Và từ định lý hình học của Ptolemy, ta có cặp **công thức cộng góc** (Angle Addition Formulas) nền tảng:

$$
\begin{aligned}
\sin(\alpha + \beta) &= \sin\alpha\cos\beta + \cos\alpha\sin\beta \\
\cos(\alpha + \beta) &= \cos\alpha\cos\beta - \sin\alpha\sin\beta
\end{aligned}
$$
:::

:::example Ví dụ từng bước: Đo khoảng cách băng qua sông không cần lội nước
Giả sử các kỹ sư muốn đo chiều rộng hoặc khoảng cách giữa hai trạm quan sát $A$ và $B$ bên kia bờ một hẻm núi sâu. Từ vị trí đứng $C$, họ đo được khoảng cách tới $A$ là $b = 120\text{ m}$, khoảng cách tới $B$ là $a = 150\text{ m}$, và góc kẹp giữa hai tia ngắm là $\widehat{ACB} = 60^\circ$. Hãy tính khoảng cách $c = AB$.

1. **Xác định dữ kiện cho Định lý Cosin:**
   Tam giác $ABC$ có hai cạnh kề $a = 150\text{ m}$, $b = 120\text{ m}$ và góc xen giữa $C = 60^\circ$.
2. **Áp dụng công thức $c^2 = a^2 + b^2 - 2ab\cos C$:**
   Biết rằng $\cos 60^\circ = \frac{1}{2}$, ta thay số vào:
   $$c^2 = 150^2 + 120^2 - 2 \cdot 150 \cdot 120 \cdot \cos 60^\circ$$
3. **Tính toán từng bước:**
   $$c^2 = 22500 + 14400 - 36000 \cdot \frac{1}{2} = 36900 - 18000 = 18900$$
4. **Khai căn tìm khoảng cách $c$:**
   $$c = \sqrt{18900} = 30\sqrt{21} \approx 137{,}48\text{ m}$$

Chỉ bằng thước ngắm góc và công thức của các nhà thiên văn cổ đại, kỹ sư đã đo được chính xác khoảng cách qua hẻm núi mà không phải giăng thước dây qua vực thẳm!
:::

:::diagram ex-trig-canyon | Đo khoảng cách qua hẻm núi bằng Định lý Cosin
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Ngày nay, lượng giác hiện diện trong hầu hết mọi công nghệ quanh bạn:
- **Âm nhạc & Xử lý tín hiệu (DSP):** Mọi âm thanh phức tạp của đàn guitar hay giọng nói đều có thể tách thành tổng các sóng $\sin$ và $\cos$ ở các tần số khác nhau — nền tảng của nén file MP3 và lọc nhiễu âm thanh.
- **Đồ họa máy tính & Game 3D:** Mỗi khi nhân vật trong game xoay góc nhìn hoặc ánh sáng phản chiếu lên bề mặt vật thể, GPU đang thực hiện hàng tỷ phép tính $\sin, \cos$ và tích vô hướng mỗi giây.
- **Định vị GPS & Viễn thông:** Hệ thống vệ tinh GPS xác định vị trí điện thoại của bạn bằng phép tam giác đạc cầu (Spherical Trigonometry), đồng thời sóng Wi-Fi và 5G truyền dữ liệu bằng cách điều biến biên độ và pha của sóng lượng giác.

Để tiếp nối hành trình khám phá hình học và sóng dao động, hãy đọc thêm:
- Nền tảng tam giác vuông đằng sau đồng nhất thức $\sin^2\theta + \cos^2\theta = 1$ trong [Định lý Pythagoras](/math/thcs/pythagorean-theorem).
- Cách sóng lượng giác liên kết kỳ diệu với hàm mũ trong [Số phức & Phương trình bậc ba bị nguyền rủa](/math/thpt/complex-numbers-and-cardano).
- Cách cộng hàng loạt sóng $\sin$ và $\cos$ để tái tạo mọi tín hiệu trong [Phân tích Fourier](/math/university/fourier-analysis).
- Cách tính tốc độ biến thiên của chuyển động tròn và dao động điều hòa trong [Đạo hàm & Tích phân: Cuộc chiến Newton vs. Leibniz](/math/thpt/calculus-newton-leibniz).

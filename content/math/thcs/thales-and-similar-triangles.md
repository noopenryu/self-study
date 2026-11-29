---
title: "Định lý Thales & Tam giác đồng dạng (Thales's Theorem & Similar Triangles)"
subtitle: "Chiều cao Kim tự tháp Khufu từng là bí ẩn bất khả thi — cho đến khi một nhà thông thái cắm chiếc gậy xuống cát"
description: "Câu chuyện Thales đo chiều cao Đại Kim tự tháp bằng chiếc bóng nắng, bản chất trực quan của tỷ lệ đồng dạng và Định lý Thales trong hình học phẳng."
level: "thcs"
era: "~600 TCN"
mathematician: "Thales xứ Miletus"
categoryId: "math-thcs-geometry"
difficulty: 1
sortOrder: 2
tags:
  - "hình học"
  - "thales"
  - "tam giác đồng dạng"
  - "tỷ lệ"
  - "thcs"
---

:::story Chiếc gậy gỗ và bóng râm của Đại Kim tự tháp
Khoảng năm 600 trước Công nguyên, một thương nhân kiêm triết gia người Hy Lạp tên là Thales đặt chân đến vùng đất sa mạc Giza. Sừng sững trước mắt ông là Đại Kim tự tháp Khufu — công trình bằng đá vôi khổng lồ đã đứng vững suốt gần hai thiên niên kỷ. Ngay cả các tư tế Ai Cập thông thái nhất lúc bấy giờ cũng lắc đầu khi được hỏi chính xác kim tự tháp cao bao nhiêu: không ai có thể thả một sợi dây dọi xuyên qua hàng triệu tấn đá từ đỉnh xuống tâm đáy.

Thales mỉm cười, không trèo lên đỉnh tháp mà chỉ xin một cây gậy thẳng và chờ ánh nắng mặt trời. Ông cắm chiếc gậy vuông góc xuống nền cát phẳng cạnh kim tự tháp và kiên nhẫn quan sát vệt bóng nắng dịch chuyển dần theo giờ. Khi mặt trời lên tới một góc sao cho chiều dài bóng chiếc gậy in trên cát **đúng bằng** chiều dài thật của chiếc gậy, Thales lập tức ra lệnh đo chiều dài bóng của Kim tự tháp tính từ tâm đáy.

Trong khoảnh khắc ấy, tia nắng mặt trời song song tạo ra hai tam giác vuông thu phóng hoàn hảo: một tam giác tí hon của chiếc gậy, một tam giác khổng lồ của kim tự tháp. Vì ở tam giác nhỏ, cạnh đứng bằng cạnh nằm ngang, nên ở tam giác lớn, chiều cao kim tự tháp cũng phải bằng đúng độ dài bóng của nó! Không cần leo trèo, không cần công cụ phức tạp, Thales đã chứng minh một tư duy làm thay đổi lịch sử nhân loại: *cái không thể đo trực tiếp có thể được suy ra từ tỷ lệ của cái nằm ngay trong tầm tay.*
:::

:::mathematician Thales xứ Miletus | ~624 – ~546 TCN • Hy Lạp cổ đại (Ionia)
Được Aristotle tôn vinh là triết gia và nhà khoa học đầu tiên trong lịch sử phương Tây, Thales sống tại thành phố cảng Miletus sầm uất (nay thuộc Thổ Nhĩ Kỳ). Trước ông, tri thức thường được truyền lại dưới dạng thần thoại hoặc công thức kinh nghiệm không giải thích. Thales là người tiên phong đặt ra nguyên tắc chứng minh suy diễn trong hình học: khẳng định rằng đường kính chia đôi đường tròn, hai góc ở đáy tam giác cân bằng nhau, và hai góc đối đỉnh luôn bằng nhau. Ông cũng nổi tiếng khi dự đoán chính xác hiện tượng nhật thực năm 585 TCN.
:::

:::timeline Dòng thời gian lịch sử
- **~600 TCN** — Thales sang Ai Cập học tập, dùng bóng nắng và tỷ lệ đồng dạng để đo chiều cao Đại Kim tự tháp Khufu cũng như khoảng cách tàu biển ngoài khơi.
- **~585 TCN** — Thales dự đoán năm xảy ra nhật thực toàn phần giữa trận chiến của người Lydia và người Media, khiến hai bên kinh ngạc đình chiến.
- **~300 TCN** — Euclid trình bày có hệ thống lý thuyết tỷ lệ của Eudoxus và Định lý Thales trong *Cơ sở* (*Elements*), Quyển VI, Mệnh đề 2.
- **~240 TCN** — Eratosthenes kết hợp tính chất góc so le trong của hai đường thẳng song song với phép đo cung tròn để tính chu vi Trái Đất chính xác đến kinh ngạc.
- **Thế kỷ XVII** — Girard Desargues và các họa sĩ thời Phục hưng phát triển hình học xạ ảnh (projective geometry) dựa trên phép chiếu đồng dạng và đường thẳng song song.
:::

## Hiểu bản chất thật đơn giản

Hãy hình dung bạn đang dùng điện thoại phóng to (zoom) một bức ảnh chụp một tam giác. Khi bạn kéo ngón tay phóng to bức ảnh lên gấp $2$ lần, mọi đường nét đều dài ra gấp $2$ lần, nhưng hình dáng tam giác không hề bị méo đi chút nào: ba góc của tam giác vẫn giữ nguyên số đo như cũ!

Trong toán học, hai hình có **hình dáng giống hệt nhau** (các góc tương ứng bằng nhau) nhưng **kích thước được phóng to hoặc thu nhỏ theo cùng một hệ số** $k$ được gọi là hai hình **đồng dạng** (*similar figures*).

Điều kỳ diệu xảy ra khi bạn cắt một tam giác lớn $\triangle ABC$ bằng một nhát kéo thẳng $MN$ song song với cạnh đáy $BC$ (với $M \in AB$, $N \in AC$). Vì $MN \parallel BC$, các góc đồng vị sinh ra đều bằng nhau từng đôi một. Kết quả là tam giác nhỏ $\triangle AMN$ ở phần chóp chính là "phiên bản thu nhỏ" hoàn hảo của tam giác mẹ $\triangle ABC$. Điều này kéo theo hai hệ quả tự nhiên:
1. Các phần đoạn thẳng bị chia trên hai cạnh bên có tỷ lệ y hệt nhau (ví dụ nếu $MN$ cắt ở vị trí $1/3$ từ đỉnh xuống, thì cả $AM/AB$ lẫn $AN/AC$ đều bằng $1/3$).
2. Nếu tam giác bị thu nhỏ bao nhiêu lần theo chiều dọc cạnh bên, thì cạnh đáy $MN$ cũng bị thu nhỏ bấy nhiêu lần so với đáy $BC$.

:::visual thales-sun-shadow | Bóng nắng và Kim tự tháp
Kéo thanh trượt góc mặt trời để thấy bóng cây gậy và bóng Kim tự tháp đổi theo, nhưng tỉ số $H/h = S/s$ luôn giữ nguyên.
:::

:::theorem Định lý Thales & Tam giác đồng dạng (Thales's Theorem & Similar Triangles)
**1. Định lý Thales (Intercept Theorem):**
Nếu một đường thẳng song song với một cạnh của tam giác và cắt hai cạnh còn lại, thì nó định ra trên hai cạnh đó những đoạn thẳng tương ứng tỷ lệ. Cụ thể, trong $\triangle ABC$ với $M \in AB$, $N \in AC$ và $MN \parallel BC$:

$$\frac{AM}{AB} = \frac{AN}{AC}, \qquad \frac{AM}{MB} = \frac{AN}{NC}$$

**2. Hệ quả Định lý Thales:**
Đường thẳng $MN \parallel BC$ tạo thành một tam giác mới đồng dạng với tam giác đã cho ($\triangle AMN \sim \triangle ABC$), tức ba cạnh tương ứng tỷ lệ theo cùng một **tỷ số đồng dạng (scale factor)** $k$:

$$\frac{AM}{AB} = \frac{AN}{AC} = \frac{MN}{BC} = k$$

**3. Ba trường hợp đồng dạng của hai tam giác:**
Hai tam giác đồng dạng nếu thỏa mãn một trong ba điều kiện:
- **Góc - Góc (AA):** Có hai cặp góc tương ứng bằng nhau.
- **Cạnh - Góc - Cạnh (SAS):** Có hai cặp cạnh tỷ lệ và góc xen giữa bằng nhau.
- **Cạnh - Cạnh - Cạnh (SSS):** Có ba cặp cạnh tương ứng tỷ lệ với nhau.
:::

:::example Ví dụ từng bước: Đo chiều rộng con sông mà không cần sang bờ bên kia
Một nhóm học sinh muốn đo chiều rộng của một khúc sông chảy thẳng (xem hai bờ sông song song với nhau). Trên bờ bên này, các bạn chọn điểm $A$ đối diện thẳng góc với một gốc cây $C$ ở bờ bên kia (tức $AC \perp$ bờ sông). Từ $A$, các bạn đi dọc bờ sông $20\text{ m}$ đến điểm $B$, cắm một cọc tiêu tại $M$ nằm giữa $A$ và $B$ sao cho $AM = 12\text{ m}$ và $MB = 8\text{ m}$. Tiếp đó, từ $B$ các bạn đi vuông góc ra xa bờ sông tới điểm $D$ sao cho ba điểm $C, M, D$ thẳng hàng. Đo được $BD = 18\text{ m}$. Hãy tính chiều rộng $AC$ của khúc sông.

**Lời giải:**

**Bước 1: Kiểm tra tính đồng dạng của hai tam giác.**
Xét hai tam giác vuông $\triangle MAC$ (vuông tại $A$) và $\triangle MBD$ (vuông tại $B$):
- $\widehat{MAC} = \widehat{MBD} = 90^\circ$.
- $\widehat{AMC} = \widehat{BMD}$ (hai góc đối đỉnh do $C, M, D$ thẳng hàng).

Do đó, $\triangle MAC \sim \triangle MBD$ theo trường hợp **Góc - Góc (AA)**.

**Bước 2: Thiết lập tỷ lệ các cạnh tương ứng.**
Vì $\triangle MAC \sim \triangle MBD$, hai cặp cạnh góc vuông tương ứng tỷ lệ với nhau:

$$\frac{AC}{BD} = \frac{AM}{BM}$$

**Bước 3: Thay số và tính toán.**
$$\begin{aligned}
\frac{AC}{18} &= \frac{12}{8} = \frac{3}{2} \\
AC &= 18 \times \frac{3}{2} = 27\text{ m}
\end{aligned}$$

Vậy khúc sông rộng $27\text{ m}$ — một phép đo chính xác mà không cần bất kỳ ai phải lội xuống nước!
:::

:::diagram ex-thales-river | Đo bề rộng sông: $AM=12$ m, $MB=8$ m, $BD=18$ m nên $AC=27$ m.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Tư duy về tỷ lệ đồng dạng của Thales là xương sống của mọi bản đồ địa lý, bản vẽ kiến trúc và kỹ thuật đồ họa máy tính hiện đại. Mỗi khi bạn phóng to một phông chữ vector trên màn hình hay kiến trúc sư dựng mô hình thu nhỏ tỷ lệ $1:100$ của một tòa nhà chọc trời, họ đang trực tiếp áp dụng tính bất biến của góc và tỷ số đồng dạng. Trong quang học và nhiếp ảnh, định luật máy ảnh lỗ kim (pinhole camera) cũng dựa trên hai tam giác đồng dạng qua tiêu điểm ống kính: vật thể càng xa, ảnh thu được càng nhỏ theo đúng tỷ lệ khoảng cách. Hơn nữa, khái niệm tam giác vuông đồng dạng còn là nền tảng trực tiếp khai sinh ra ngành lượng giác học: chỉ cần cố định một góc nhọn $\alpha$, tỷ số giữa cạnh đối và cạnh huyền ($\sin \alpha$) luôn giữ nguyên bất kể tam giác to hay nhỏ.

Khám phá thêm các chủ đề nối tiếp từ bài học này:
- [Định lý Pythagoras](/math/thcs/pythagorean-theorem) — định lý song hành cùng Thales trong mọi bài toán tam giác vuông (thực chất có một cách chứng minh Pythagoras cực ngắn dùng chính tam giác đồng dạng!).
- [Số Pi (π) & Cuộc rượt đuổi vòng tròn của Archimedes](/math/thcs/pi-and-archimedes) — vì sao mọi đường tròn đều đồng dạng với nhau nên tỷ số $C/d$ luôn là hằng số $\pi$.
- [Lượng giác & Thiên văn học cổ đại](/math/thpt/trigonometry-and-astronomy) — cách tỷ số cạnh trong các tam giác đồng dạng giúp đo khoảng cách tới Mặt Trăng và các hành tinh.

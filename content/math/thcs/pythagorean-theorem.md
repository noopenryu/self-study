---
title: "Định lý Pythagoras (Pythagorean Theorem)"
subtitle: "Từ những sợi dây thừng 12 nút bên bờ sông Nile đến viên gạch nền tảng của hình học và không gian"
description: "Khám phá hành trình lịch sử của Định lý Pythagoras từ người Babylon, Ai Cập cổ đại đến chứng minh bằng hình vuông ghép hình tuyệt đẹp và ứng dụng trong đo đạc không gian."
level: "thcs"
era: "~1800 – 500 TCN"
mathematician: "Người Babylon, Pythagoras & Euclid"
categoryId: "math-thcs-geometry"
difficulty: 1
sortOrder: 1
tags:
  - "hình học"
  - "tam giác vuông"
  - "pythagoras"
  - "lịch sử toán học"
  - "thcs"
---

:::story Sợi dây thừng 12 nút bên bờ sông Nile
Mỗi mùa hè, dòng sông Nile lại dâng nước ngập trắng cả một vùng châu thổ phì nhiêu ở Ai Cập cổ đại. Khi nước rút, lớp phù sa màu mỡ ở lại, nhưng toàn bộ ranh giới giữa các thửa ruộng đều bị xóa sạch. Các viên chức đo đạc thời Pharaoh — được người Hy Lạp gọi là những "người căng dây" (*harpedonaptai*) — phải lập tức chia lại đất cho nông dân để kịp vụ mùa mới và tính thuế công bằng.

Họ không có thước đo góc điện tử hay máy thủy bình laser. Trong tay họ chỉ có một công cụ tưởng chừng hết sức tầm thường: một sợi dây thừng được thắt đúng 12 nút chia thành 12 đoạn bằng nhau. Ba người thợ cầm sợi dây ấy bước ra bãi đất bùn. Một người giữ chặt nút đầu và nút cuối chập vào nhau, hai người còn lại kéo căng dây tạo thành một tam giác có ba cạnh lần lượt dài $3$, $4$ và $5$ đơn vị. Kỳ lạ thay, góc kẹp giữa cạnh $3$ và cạnh $4$ luôn bật ra thành một góc vuông hoàn hảo $90^\circ$!

Thế nhưng, hơn một nghìn năm trước khi cái tên Pythagoras vang danh ở Hy Lạp, trên những tấm đất sét nung ở Lưỡng Hà như phiến đá *Plimpton 322* (khoảng năm 1800 TCN), các học giả Babylon đã ghi chép hàng loạt bộ ba số nguyên thỏa mãn tính chất này, thậm chí có những bộ số lớn đến kinh ngạc như $(119, 120, 169)$. Dẫu vậy, chính truyền thống toán học Hy Lạp cổ đại mới thực hiện bước nhảy vọt vĩ đại nhất: không chỉ dừng ở việc dùng mẹo thực hành, họ đặt câu hỏi *"Tại sao điều đó luôn đúng với mọi tam giác vuông?"* và đi tìm một chứng minh logic vĩnh cửu.
:::

:::mathematician Pythagoras xứ Samos | ~570 – ~495 TCN • Hy Lạp cổ đại
Sinh ra trên hòn đảo Samos bên bờ biển Aegean, Pythagoras từng du hành qua Ai Cập và Babylon để thu thập tri thức cổ xưa trước khi lập nên học viện bí truyền nổi tiếng tại Croton (miền nam nước Ý ngày nay). Với trường phái Pythagoras, "Vạn vật đều là con số" — âm nhạc, chuyển động các vì sao và hình học đều tuân theo những tỷ lệ số học hài hòa tuyệt đối. Dù bộ ba $(3, 4, 5)$ đã được biết từ lâu trước thời ông, truyền thống Hy Lạp tôn vinh Pythagoras và các môn đệ như những người đầu tiên hệ thống hóa và chứng minh định lý mang tên ông như một chân lý phổ quát.
:::

:::timeline Dòng thời gian lịch sử
- **~1800 TCN** — Người Babylon khắc phiến đất sét *Plimpton 322*, liệt kê 15 bộ ba số Pythagoras (Pythagorean triples) phục vụ tính toán đo đạc và thiên văn.
- **~1100 – 500 TCN** — Văn bản toán học Trung Hoa cổ *Chu Bễ Toán Kinh* (*Zhoubi Suanjing*) mô tả tam giác $3-4-5$ (định lý Câu Cổ) kèm hình vẽ ghép bốn tam giác vuông quanh một hình vuông.
- **~530 TCN** — Pythagoras thành lập trường phái tại Croton, đưa quan hệ giữa các cạnh tam giác vuông thành mệnh đề hình học trừu tượng.
- **~300 TCN** — Euclid ghi lại chứng minh chặt chẽ đầu tiên còn nguyên vẹn trong tác phẩm bất hủ *Cơ sở* (*Elements*), Quyển I, Mệnh đề 47, sử dụng phép biến đổi diện tích các hình vuông ("cối xay gió").
- **Thế kỷ XIX – XX** — Elisha Scott Loomis sưu tầm hơn 367 cách chứng minh khác nhau, trong đó có cả chứng minh của Tổng thống Mỹ James A. Garfield năm 1876.
:::

## Hiểu bản chất thật đơn giản

Hãy tạm quên các công thức đại số và tưởng tượng bạn có bốn mảnh bìa hình tam giác vuông giống hệt nhau. Mỗi tam giác có hai cạnh góc vuông ngắn và dài lần lượt là $a$ và $b$, còn cạnh dài nhất đối diện góc vuông (gọi là **cạnh huyền** — *hypotenuse*) có độ dài là $c$.

Bây giờ, bạn hãy ghép bốn tam giác vuông đó nằm dọc theo bốn cạnh của một hình vuông lớn có cạnh là $a + b$. Có hai cách xếp khác nhau vào cùng một khung vuông kích thước $(a+b) \times (a+b)$:

1. **Cách xếp thứ nhất:** Đặt bốn tam giác tạo thành hai cặp hình chữ nhật ở hai góc, phần diện tích trống còn lại chia thành đúng hai hình vuông nhỏ: một hình vuông cạnh $a$ (diện tích $a^2$) và một hình vuông cạnh $b$ (diện tích $b^2$).
2. **Cách xếp thứ hai:** Xoay bốn tam giác sao cho các cạnh góc vuông nối đuôi nhau dọc theo bốn mép khung vuông. Lúc này, phần trống ở chính giữa hiện ra là một hình vuông nghiêng có cạnh đúng bằng cạnh huyền $c$, tức diện tích là $c^2$.

Vì cả hai cách đều lấp cùng một khung vuông lớn và sử dụng đúng bốn tam giác giống hệt nhau, nên phần diện tích trống còn lại bắt buộc phải bằng nhau! Nói cách khác, tổng diện tích của hai hình vuông dựng trên hai cạnh góc vuông luôn vừa khít bằng diện tích của hình vuông dựng trên cạnh huyền. Không cần phép đo thước, chỉ cần cắt và ghép hình, bản chất hình học của Định lý Pythagoras đã hiện ra rực rỡ ngay trước mắt.

:::visual pythagoras-rearrangement | Ghép hình chứng minh Pythagoras
Kéo thanh trượt $a$, $b$ hoặc chọn bộ ba có sẵn, rồi bấm chạy để xem bốn tam giác xếp lại: diện tích trống chuyển từ $a^2+b^2$ sang $c^2$.
:::

:::theorem Định lý Pythagoras (Pythagorean Theorem)
Trong một tam giác vuông bất kỳ có độ dài hai cạnh góc vuông (legs) là $a, b$ và độ dài cạnh huyền (hypotenuse) là $c$, bình phương độ dài cạnh huyền bằng tổng bình phương độ dài hai cạnh góc vuông:

$$a^2 + b^2 = c^2$$

**Định lý đảo (Converse of the Pythagorean Theorem):** Nếu một tam giác có ba cạnh $a, b, c$ thỏa mãn $a^2 + b^2 = c^2$, thì tam giác đó chắc chắn là tam giác vuông, với góc vuông nằm đối diện cạnh $c$.

Từ đẳng thức cơ bản, ta suy ra công thức tính nhanh cạnh huyền hoặc một cạnh góc vuông khi biết hai cạnh còn lại:

$$c = \sqrt{a^2 + b^2}, \qquad a = \sqrt{c^2 - b^2}$$
:::

:::example Ví dụ từng bước: Chiếc thang tựa vào tường
Một chiếc thang dài $5\text{ m}$ được dựng dựa vào bức tường thẳng đứng của ngôi nhà. Chân thang đặt cách chân tường $3\text{ m}$ trên mặt sân nằm ngang. Hỏi đỉnh thang chạm tới độ cao bao nhiêu mét so với mặt đất? Nếu muốn đỉnh thang vươn tới độ cao $4{,}8\text{ m}$, cần kéo chân thang lại gần tường hơn bao nhiêu mét?

**Lời giải:**

**Bước 1: Xác định mô hình tam giác vuông.**
Bức tường thẳng đứng vuông góc với mặt sân nằm ngang, nên đoạn tường, đoạn mặt sân và chiếc thang tạo thành một tam giác vuông. Trong đó:
- Cạnh huyền (chiều dài chiếc thang): $c = 5\text{ m}$.
- Cạnh góc vuông thứ nhất (khoảng cách từ chân tường tới chân thang): $a = 3\text{ m}$.
- Cạnh góc vuông thứ hai (độ cao đỉnh thang): $b$ (chưa biết).

**Bước 2: Áp dụng Định lý Pythagoras để tìm $b$.**
$$\begin{aligned}
a^2 + b^2 &= c^2 \\
3^2 + b^2 &= 5^2 \\
9 + b^2 &= 25 \\
b^2 &= 25 - 9 = 16 \\
b &= \sqrt{16} = 4\text{ m}
\end{aligned}$$
Vậy đỉnh thang chạm tới bức tường ở độ cao $4\text{ m}$.

**Bước 3: Tính vị trí mới khi đỉnh thang ở độ cao $b' = 4{,}8\text{ m}$.**
Chiều dài thang không đổi vẫn là $c = 5\text{ m}$. Gọi khoảng cách chân thang mới tới chân tường là $a'$:
$$\begin{aligned}
(a')^2 + (4{,}8)^2 &= 5^2 \\
(a')^2 + 23{,}04 &= 25 \\
(a')^2 &= 25 - 23{,}04 = 1{,}96 \\
a' &= \sqrt{1{,}96} = 1{,}4\text{ m}
\end{aligned}$$
Khoảng cách cần kéo chân thang lại gần tường là: $3 - 1{,}4 = 1{,}6\text{ m}$.
:::

:::diagram ex-pythagoras-ladder | Chiếc thang 5 m: chân thang cách tường 3 m thì chạm tường ở độ cao 4 m.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Định lý Pythagoras không nằm yên trong sách giáo khoa cổ điển mà ẩn mình trong hầu hết công nghệ hiện đại. Trên mặt phẳng tọa độ hai chiều, khoảng cách giữa hai điểm $A(x_1, y_1)$ và $B(x_2, y_2)$ thực chất chính là cạnh huyền của một tam giác vuông: $d = \sqrt{(x_2 - x_1)^2 + (y_2 - y_1)^2}$. Từ màn hình điện thoại tính khoảng cách chạm tay, thuật toán tìm đường ngắn nhất trên bản đồ số, đến hệ thống định vị GPS đo khoảng cách trong không gian ba chiều ($d = \sqrt{\Delta x^2 + \Delta y^2 + \Delta z^2}$), mọi phép đo khoảng cách Euclid đều bắt nguồn từ định lý $2500$ năm tuổi này. Thậm chí trong thuyết tương đối của Einstein, dạng tổng quát hóa với dấu trừ tạo nên thước đo không-thời gian của vũ trụ.

Để tiếp tục hành trình khám phá hình học và đại số liên quan, bạn có thể đọc tiếp:
- [Định lý Thales & Tam giác đồng dạng](/math/thcs/thales-and-similar-triangles) — cách dùng tỷ lệ tam giác để đo những khoảng cách không thể với tới.
- [Số Pi (π) & Cuộc rượt đuổi vòng tròn của Archimedes](/math/thcs/pi-and-archimedes) — nơi định lý Pythagoras được lặp đi lặp lại để tính chu vi đa giác $96$ cạnh.
- [Lượng giác & Thiên văn học cổ đại](/math/thpt/trigonometry-and-astronomy) — sự mở rộng tự nhiên của tam giác vuông sang các hàm $\sin$, $\cos$ và hệ thức $\sin^2\alpha + \cos^2\alpha = 1$.

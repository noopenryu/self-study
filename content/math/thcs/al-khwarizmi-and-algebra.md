---
title: "Phương trình bậc hai & Sự ra đời của Đại số (Algebra)"
subtitle: "Từ những bức tường đất nung ở Baghdad thế kỷ IX đến chữ x quen thuộc trong vở học sinh hôm nay"
description: "Câu chuyện về al-Khwarizmi tại Ngôi nhà Trí tuệ Baghdad, cách hoàn thành bình phương bằng hình học và công thức nghiệm phương trình bậc hai."
level: "thcs"
era: "820 SCN – XVI"
mathematician: "Muhammad ibn Musa al-Khwarizmi"
categoryId: "math-thcs-algebra"
difficulty: 2
sortOrder: 2
tags:
  - "đại số"
  - "phương trình bậc hai"
  - "al-khwarizmi"
  - "hoàn thành bình phương"
  - "thcs"
---

:::story Ngôi nhà Trí tuệ bên dòng sông Tigris
Vào đầu thế kỷ IX, thành phố Baghdad rực rỡ ánh đèn dầu và tiếng bàn luận học thuật sôi nổi. Tại **Ngôi nhà Trí tuệ** (*Bayt al-Hikma*) — thư viện và học viện hoàng gia do Caliph al-Ma'mun bảo trợ — các học giả dịch thuật sách vở từ Hy Lạp, Ấn Độ và Ba Tư về chung một mái nhà. Trong số đó có một nhà thiên văn kiêm toán học lỗi lạc đến từ vùng Khwarazm (Uzbekistan ngày nay): **Muhammad ibn Musa al-Khwarizmi**.

Khoảng năm 820 SCN, al-Khwarizmi viết một cuốn sách nhỏ với mục đích cực kỳ thực tế: giúp các thẩm phán, thương nhân và kỹ sư chia thừa kế, đo đạc ruộng đất hay tính toán kênh đào. Trong cuốn sách ấy chưa hề có ký hiệu $x$, dấu bằng $=$, hay dấu cộng $+$. Mọi phương trình đều được ông viết hoàn toàn bằng lời văn! Một bài toán quen thuộc như $x^2 + 10x = 39$ được ông mô tả là: *"Một bình phương và mười căn của nó cộng lại bằng ba mươi chín."*

Tên cuốn sách tiếng Ả Rập của ông có chứa cụm từ ***al-jabr*** — nghĩa là *"sự khôi phục hay bù đắp"* (chuyển một số hạng bị trừ từ vế này sang vế kia thành cộng). Khi sách được dịch sang tiếng Latin tại châu Âu, từ *al-jabr* biến thành **Algebra** (Đại số), còn tên gọi *al-Khwarizmi* được Latin hóa thành *Algoritmi*, khai sinh ra từ **Algorithm** (Thuật toán) trong tin học ngày nay!
:::

:::mathematician Muhammad ibn Musa al-Khwarizmi | ~780 – ~850 SCN • Thời kỳ Hoàng kim Hồi giáo (Baghdad)
Là học giả tiêu biểu nhất của Ngôi nhà Trí tuệ tại Baghdad, al-Khwarizmi được tôn xưng là "Cha đẻ của Đại số học". Bên cạnh cuốn *Al-Kitab al-Mukhtasar fi Hisab al-Jabr wal-Muqabala* hệ thống hóa sáu dạng phương trình bậc nhất và bậc hai cùng cách giải tổng quát, ông còn viết sách truyền bá hệ chữ số thập phân Ấn Độ (từ $0$ đến $9$) sang thế giới Ả Rập và châu Âu, đồng thời hiệu đính bản đồ thế giới cổ đại của Ptolemy.
:::

:::timeline Dòng thời gian lịch sử
- **~1800 TCN** — Người Babylon biết cách giải các bài toán thực chất là phương trình bậc hai bằng phương pháp hình học cắt ghép diện tích.
- **~628 SCN** — Nhà toán học Ấn Độ **Brahmagupta** đưa ra quy tắc giải phương trình bậc hai có xét đến cả số âm và số $0$.
- **~820 SCN** — **al-Khwarizmi** xuất bản tác phẩm đặt tên cho ngành Đại số (*al-jabr*), trình bày chứng minh trực quan bằng ghép hình vuông.
- **1545 – 1591** — Gerolamo Cardano công bố cách giải phương trình bậc ba; **François Viète** đưa các chữ cái vào làm ký hiệu đại số tổng quát.
- **1637** — **René Descartes** hoàn thiện hệ ký hiệu hiện đại với $x, y, z$ cho ẩn số và $a, b, c$ cho hằng số, tạo ra dáng dấp phương trình ngày nay.
:::

## Hiểu bản chất thật đơn giản

Tại sao công thức nghiệm phương trình bậc hai $\frac{-b \pm \sqrt{b^2 - 4ac}}{2a}$ lại có dạng kỳ lạ như vậy? Đừng học vẹt công thức — hãy nhìn bằng đôi mắt hình học của al-Khwarizmi để tự tìm lại nó với bài toán cổ điển:

$$x^2 + 10x = 39$$

Hãy tưởng tượng $x^2$ là diện tích một hình vuông màu xanh có cạnh $x$. Còn $10x$ là diện tích một hình chữ nhật có chiều dài $10$ và chiều rộng $x$. Để ghép đẹp vào hình vuông, ta cắt đôi hình chữ nhật $10x$ thành **hai dải bằng nhau**, mỗi dải có kích thước $5 \times x$, rồi dán một dải vào cạnh phải và một dải vào cạnh dưới của hình vuông $x^2$.

Bây giờ, bạn nhìn thấy một hình vuông lớn hơn hẳn, nhưng bị **khuyết mất một mẩu vuông ở góc dưới bên phải**! Mẩu khuyết đó có cạnh đúng bằng $5$ và $5$, nên diện tích của nó là $5^2 = 25$.

Tổng diện tích phần đã có ban đầu là $x^2 + 10x = 39$. Nếu ta **điền bù vào góc khuyết** một mảnh vuông diện tích $25$, thì hình vuông mới được lấp đầy hoàn hảo có cạnh là $(x + 5)$ và tổng diện tích trở thành:

$$(x + 5)^2 = 39 + 25 = 64$$

Bình phương một cạnh dương bằng $64$, suy ra ngay cạnh hình vuông lớn $x + 5 = 8$, tức $x = 3$! (Trong đại số hiện đại có xét số âm, $(x+5)$ còn có thể bằng $-8$, cho thêm nghiệm $x = -13$). Phương pháp thiên tài này mang tên **hoàn thành bình phương** (*completing the square*), và chỉ cần làm đúng y hệt các bước đó với hệ số tổng quát $a, b, c$, công thức nghiệm huyền thoại sẽ tự động rơi ra!

:::visual completing-the-square | Hoàn thiện hình vuông
Kéo thanh trượt hệ số để xem phần khuyết của hình vuông được bù lại, và các nghiệm xuất hiện trên parabol.
:::

:::theorem Phương trình bậc hai & Công thức nghiệm (Quadratic Formula)
Một phương trình bậc hai một ẩn có dạng chuẩn:

$$ax^2 + bx + c = 0 \qquad (a \ne 0)$$

Bằng phương pháp hoàn thành bình phương, đặt **biệt thức (discriminant)** $\Delta = b^2 - 4ac$:

- Nếu $\Delta > 0$: Phương trình có **hai nghiệm thực phân biệt**:
$$x_{1,2} = \frac{-b \pm \sqrt{\Delta}}{2a} = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}$$
- Nếu $\Delta = 0$: Phương trình có **nghiệm kép**:
$$x_1 = x_2 = -\frac{b}{2a}$$
- Nếu $\Delta < 0$: Phương trình **vô nghiệm thực** (không cắt trục hoành).

**Định lý Viète (Vieta's Formulas):** Khi phương trình có hai nghiệm $x_1, x_2$, tổng và tích của chúng liên hệ trực tiếp với các hệ số mà không cần giải tìm nghiệm:

$$x_1 + x_2 = -\frac{b}{a}, \qquad x_1 \cdot x_2 = \frac{c}{a}$$
:::

:::example Ví dụ từng bước: Quỹ đạo ném bóng và thiết kế vườn hoa
**Bài toán:** Một bác nông dân có một mảnh vườn hình chữ nhật với tổng chu vi là $28\text{ m}$ và diện tích là $45\text{ m}^2$. Hãy tìm chiều dài và chiều rộng của mảnh vườn đó.

**Lời giải:**

**Bước 1: Chuyển bài toán lời văn thành phương trình đại số.**
Nửa chu vi mảnh vườn (tổng chiều dài và chiều rộng) là: $28 : 2 = 14\text{ m}$.
Gọi chiều rộng mảnh vườn là $x\text{ (m)}$ (với $0 < x < 14$). Khi đó chiều dài sẽ là $(14 - x)\text{ (m)}$.
Theo giả thiết diện tích bằng $45\text{ m}^2$, ta lập được phương trình:

$$x(14 - x) = 45$$

**Bước 2: Đưa về dạng chuẩn $ax^2 + bx + c = 0$.**
$$\begin{aligned}
14x - x^2 &= 45 \\
x^2 - 14x + 45 &= 0
\end{aligned}$$
Ta xác định được các hệ số: $a = 1$, $b = -14$, $c = 45$.

**Bước 3: Tính biệt thức $\Delta$ và giải bằng công thức nghiệm.**
$$\Delta = b^2 - 4ac = (-14)^2 - 4 \cdot 1 \cdot 45 = 196 - 180 = 16 > 0$$

Vì $\Delta = 16 > 0$ (và $\sqrt{\Delta} = 4$), phương trình có hai nghiệm phân biệt:

$$\begin{aligned}
x_1 &= \frac{-(-14) + 4}{2 \cdot 1} = \frac{18}{2} = 9 \\
x_2 &= \frac{-(-14) - 4}{2 \cdot 1} = \frac{10}{2} = 5
\end{aligned}$$

(Chú ý: Ta cũng có thể thấy nhanh bằng Định lý Viète: hai số có tổng $14$ và tích $45$ chính là $5$ và $9$!)

**Bước 4: Kết luận.**
Nếu chọn chiều rộng là $5\text{ m}$ thì chiều dài là $14 - 5 = 9\text{ m}$ (nghiệm $x = 9$ ứng với vai trò hoán đổi chiều dài). Vậy mảnh vườn có kích thước **$5\text{ m} \times 9\text{ m}$**.
:::

:::diagram ex-quadratic-garden | Vườn hoa: x² − 14x + 45 = 0 có Δ = 16, nghiệm x = 5 và x = 9.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Từ quy tắc biến đổi cân bằng của al-Khwarizmi, phương trình bậc hai trở thành công cụ thiết yếu để mô tả thế giới chuyển động. Khi bạn đá một quả bóng lên trời hay phóng một con tàu vũ trụ, quỹ đạo rơi tự do dưới trọng lực tuân theo một đường parabol bậc hai ($h(t) = -\frac{1}{2}gt^2 + v_0 t + h_0$). Giải phương trình bậc hai giúp kỹ sư tính chính xác thời điểm vật chạm đất hoặc tầm cao cực đại. Trong kinh tế, bài toán tối ưu lợi nhuận dựa trên giá bán và sản lượng cũng quy về tìm đỉnh của hàm bậc hai. Và đặc biệt, khi chạm trán trường hợp $\Delta < 0$ tưởng chừng "vô nghiệm", các nhà toán học thế kỷ XVI đã không bỏ cuộc mà khai sinh ra cả một thế giới số mới kỳ diệu: số phức!

Tiếp tục hành trình khám phá đại số và giải thuật:
- [Số phức & Cuộc đối đầu của Cardano](/math/thpt/complex-numbers-and-cardano) — chuyện gì xảy ra khi căn bậc hai của số âm ($\Delta < 0$) bất ngờ xuất hiện trong lời giải phương trình bậc ba?
- [Định lý Pythagoras](/math/thcs/pythagorean-theorem) — nơi các phương trình bậc hai tự nhiên xuất hiện trong bài toán khoảng cách hình học.
- [Số nguyên tố & Chứng minh bất tử của Euclid](/math/thcs/euclid-and-prime-numbers) — khám phá nền móng số học song hành cùng đại số.

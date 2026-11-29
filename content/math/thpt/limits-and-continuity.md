---
title: "Giới hạn & Tính liên tục: Nghệ thuật nhìn qua kính lúp (Limits & Continuity)"
subtitle: "Từ nghịch lý Achilles đuổi theo con rùa đến trò chơi thử thách độ chính xác giúp hóa giải phép chia 0/0"
description: "Khám phá trực giác về giới hạn hàm số, cách nhìn thật sát chứ không chạm để xử lý dạng vô định 0/0, ý nghĩa vẽ không nhấc bút của tính liên tục và trò chơi epsilon-delta."
level: "thpt"
era: "Thế kỷ V TCN – 1872"
mathematician: "Zeno, Augustin-Louis Cauchy & Karl Weierstrass"
categoryId: "math-thpt-calculus-prob"
difficulty: 1
sortOrder: 1
tags:
  - "giới hạn"
  - "tính liên tục"
  - "nghịch lý Zeno"
  - "Cauchy"
  - "Weierstrass"
  - "giải tích"
---

:::story Cuộc rượt đuổi bất tận của Achilles và con rùa
Thế kỷ V trước Công nguyên, triết gia Hy Lạp **Zeno thành Elea** đặt ra một câu đố khiến cả thế giới cổ đại đau đầu suốt hơn hai thiên niên kỷ: Dũng sĩ **Achilles** chạy nhanh gấp mười lần một con rùa, nhưng chấp con rùa xuất phát trước $100$ mét. Khi Achilles chạy hết $100$ mét đầu tiên, con rùa đã bò thêm được $10$ mét. Khi Achilles chạy nốt $10$ mét đó, con rùa lại nhích thêm $1$ mét. Cứ thế mãi: hết $0{,}1$ mét, rồi $0{,}01$ mét... Mỗi lần Achilles tới chỗ con rùa vừa đứng, con rùa lại ở phía trước một chút. Phải chăng Achilles *không bao giờ* đuổi kịp con rùa?

Nghịch lý này ám ảnh toán học mãi cho đến thế kỷ XIX. Khi Newton và Leibniz sáng tạo ra giải tích ở thế kỷ XVII, họ vẫn dùng những "lượng vô cùng bé" khá mơ hồ — bị nhà triết học George Berkeley chế giễu là *"bóng ma của những đại lượng đã chết"*. Chỉ khi **Augustin-Louis Cauchy** và sau đó là **Karl Weierstrass** định nghĩa chặt chẽ khái niệm **Giới hạn (Limit)**, toán học mới chứng minh rành mạch rằng tổng vô hạn các bước chạy ngắn dần $100 + 10 + 1 + 0{,}1 + \cdots$ thực chất **hội tụ** về đúng con số hữu hạn $\frac{1000}{9} \approx 111{,}11$ mét — nơi Achilles vượt qua con rùa một cách nhẹ nhàng!
:::

:::mathematician Zeno, Augustin-Louis Cauchy & Karl Weierstrass | ~490–430 TCN • 1789–1857 (Pháp) • 1815–1897 (Đức)
**Zeno thành Elea** nổi tiếng với các nghịch lý về chuyển động và vô hạn, buộc nhân loại phải suy nghĩ nghiêm túc về bản chất của liên tục và rời rạc. Hơn hai nghìn năm sau, **Augustin-Louis Cauchy** đặt nền móng cho Giải tích hiện đại bằng định nghĩa giới hạn và tính liên tục bằng đại số, còn **Karl Weierstrass** hoàn thiện sự chặt chẽ tuyệt đối với ngôn ngữ $\varepsilon - \delta$ (epsilon–delta) trứ danh mà ngày nay mọi sinh viên toán đều học.
:::

:::timeline Dòng thời gian lịch sử
- **~450 TCN** — Zeno nêu ra các nghịch lý chuyển động (Achilles và con rùa, mũi tên bay), chất vấn việc cộng vô hạn các đoạn nhỏ.
- **~250 TCN** — Archimedes dùng phương pháp vét cạn (tiền thân của giới hạn) để tính diện tích hình tròn và parabol.
- **1665–1684** — Newton và Leibniz dùng khái niệm vô cùng bé để sáng lập giải tích, nhưng thiếu nền tảng logic chặt chẽ cho phép chia $0/0$.
- **1821** — Augustin-Louis Cauchy xuất bản *Cours d'Analyse*, lần đầu định nghĩa giới hạn và hàm liên tục bằng ngôn ngữ đại số rõ ràng.
- **1861–1872** — Karl Weierstrass đưa ra định nghĩa $\varepsilon - \delta$ chặt chẽ và thậm chí chỉ ra một hàm số kỳ lạ: liên tục ở mọi nơi nhưng không có đạo hàm ở bất kỳ đâu!
:::

## Hiểu bản chất thật đơn giản

Hãy hình dung bạn đang đi trên một con đường lát đá, và ngay tại vị trí $x = 2$ có một chiếc hố nhỏ xíu (nơi hàm số bị lỗi chia cho $0$ nên không có giá trị). Nếu bạn hỏi: *"Đứng ngay tại $x = 2$ thì mặt đường cao bao nhiêu?"*, câu trả lời là **không xác định**. Nhưng nếu bạn lấy một chiếc **kính lúp** soi thật sát vùng lân cận $x = 1{,}999$ từ bên trái và $x = 2{,}001$ từ bên phải, bạn thấy mặt đường ở hai bên đều dẫn thẳng tới cùng một độ cao là $4$!

:::visual limit-microscope | Kính hiển vi giới hạn $\varepsilon$–$\delta$
Thu hẹp $\delta$ và $\varepsilon$ bằng thanh trượt để xem đầu ra bị kẹt trong dải sai số quanh giới hạn.
:::

Đó chính là tinh thần cốt lõi của **Giới hạn**:
1. **Tiến sát chứ không cần chạm:** Khi viết $\lim_{x \to a} f(x) = L$, ta *không* quan tâm $f(a)$ bằng bao nhiêu (thậm chí $f(a)$ có thể không tồn tại!). Ta chỉ quan tâm khi $x$ tiến cực gần $a$ (từ cả hai phía), $f(x)$ bị ép tiến cực gần con số $L$ nào. Nhờ vậy, giới hạn hóa giải được bài toán $0/0$ vốn là trái tim của đạo hàm.
2. **Trò chơi thử thách $\varepsilon - \delta$:** Tại sao định nghĩa của Weierstrass lại có ký hiệu $\varepsilon$ và $\delta$? Hãy coi đó như một trò chơi giữa hai người:
   - Bạn thách tôi: *"Hãy làm cho sai số đầu ra $|f(x) - L|$ nhỏ hơn $\varepsilon$ (ví dụ $\varepsilon = 0{,}001$ mm) đi!"*
   - Tôi đáp trả: *"Dễ thôi! Chỉ cần bạn giữ đầu vào $x$ nằm gần $a$ trong bán kính $\delta$ (ví dụ $|x - a| < \delta = 0{,}0005$), mọi giá trị $f(x)$ chắc chắn lọt gọn vào vùng sai số $\varepsilon$ bạn yêu cầu!"*
   Nếu với *mọi* thử thách $\varepsilon > 0$ bé đến mấy mà tôi luôn tìm được khoảng khóa $\delta > 0$ tương ứng, thì giới hạn chắc chắn bằng $L$.
3. **Tính liên tục — Vẽ không nhấc bút:** Một hàm số được gọi là **liên tục** tại điểm $x_0$ khi không có hố thủng, không có bậc nhảy đột ngột và không vọt ra vô cực: đường đi dẫn tới đâu, điểm đặt chân nằm đúng ngay đó! Trên giấy, đồ thị hàm liên tục là đường bạn có thể vẽ liền một mạch mà **không cần nhấc đầu bút lên**.

:::theorem Định nghĩa Giới hạn, Tính liên tục & Giới hạn lượng giác kinh điển
**1. Định nghĩa giới hạn ($\varepsilon - \delta$):** Ta nói $\lim_{x \to a} f(x) = L$ nếu với mọi số dương $\varepsilon > 0$ nhỏ tùy ý, luôn tồn tại một số dương $\delta > 0$ sao cho:

$$0 < |x - a| < \delta \implies |f(x) - L| < \varepsilon$$

**2. Tính liên tục tại một điểm:** Hàm số $f(x)$ liên tục tại $x_0$ khi và chỉ khi thỏa mãn đủ 3 điều kiện (có điểm đặt chân, đường dẫn hai bên gặp nhau, và điểm đặt chân khớp đúng chỗ gặp):

$$\lim_{x \to x_0} f(x) = f(x_0)$$

**3. Giới hạn lượng giác cơ bản:** Khi góc $x$ đo bằng **radian** tiến về $0$, dây cung $\sin x$ gần như trùng khít với độ dài cung $x$:

$$\lim_{x \to 0} \frac{\sin x}{x} = 1$$
:::

:::example Ví dụ từng bước: Hóa giải dạng $0/0$ và "vá lỗ hổng" để hàm liên tục
**Ví dụ 1: Khử dạng vô định $\frac{0}{0}$ bằng phân tích nhân tử.**
Tính giới hạn:
$$L = \lim_{x \to 2} \frac{x^2 - 4}{x - 2}$$

1. **Thử thay trực tiếp $x = 2$:** Tử số bằng $2^2 - 4 = 0$, mẫu số bằng $2 - 2 = 0$. Đây là dạng vô định $\frac{0}{0}$ (chiếc hố tại $x = 2$).
2. **Soi qua kính lúp ($x \neq 2$):** Vì $x$ chỉ *tiến sát* chứ không bằng $2$, nên $x - 2 \neq 0$. Ta có quyền phân tích hằng đẳng thức rồi rút gọn thừa số gây ra số $0$:
   $$\frac{x^2 - 4}{x - 2} = \frac{(x - 2)(x + 2)}{x - 2} = x + 2 \quad (\text{với } x \neq 2)$$
3. **Chốt giá trị giới hạn:** Khi $x \to 2$, biểu thức $x + 2$ tiến sát về $2 + 2 = 4$:
   $$\lim_{x \to 2} \frac{x^2 - 4}{x - 2} = \lim_{x \to 2} (x + 2) = 4$$

**Ví dụ 2: "Vá lỗ hổng" để hàm số liên tục tại $x = 2$.**
Xét hàm số được định nghĩa từng khúc:
$$f(x) = \begin{cases} \dfrac{x^2 - 4}{x - 2} & \text{nếu } x \neq 2 \\ k & \text{nếu } x = 2 \end{cases}$$
Cần chọn hằng số $k$ bằng bao nhiêu để hàm $f(x)$ liên tục tại $x = 2$?
- Từ Ví dụ 1, đường dẫn hai phía tiến về $\lim_{x \to 2} f(x) = 4$.
- Giá trị tại điểm $x = 2$ là $f(2) = k$.
- Để "vẽ không nhấc bút", điểm vá phải đặt đúng vào miệng hố: $\lim_{x \to 2} f(x) = f(2) \implies k = 4$.
:::

:::diagram ex-limit-hole-patch | Vá lỗ hổng tại x = 2 bằng k = 4
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Giới hạn và tính liên tục không chỉ là bài kiểm tra đầu vào của giải tích THPT, mà là bộ khung bảo vệ cho khoa học kỹ thuật hiện đại:
- **Định nghĩa Đạo hàm & Vận tốc tức thời:** Toàn bộ phép tính tốc độ thay đổi tức thời chỉ trở nên hợp lệ khi có giới hạn hóa giải tỉ số $\frac{0}{0}$ — xem chi tiết tại [Đạo hàm & Tích phân: Cuộc chiến Newton vs. Leibniz](/math/thpt/calculus-newton-leibniz).
- **Tính toán độ dốc và tối ưu hóa:** Sau khi có giới hạn định nghĩa đạo hàm, ta dùng đạo hàm để tìm cực đại, cực tiểu trong bài [Đạo hàm & Tối ưu hóa: Leo núi và hệ bánh răng](/math/thpt/derivatives-and-optimization).
- **Phương pháp vét cạn của người xưa:** Ý tưởng xấp xỉ hình cong bằng vô hạn đa giác thẳng mà Archimedes dùng để tính số $\pi$ chính là trực giác hình học đầu tiên của giới hạn — đọc thêm tại [Số Pi & Phương pháp vét cạn của Archimedes](/math/thcs/pi-and-archimedes).
- **Kỹ thuật số & Xử lý lỗi máy tính:** Khi lập trình mô phỏng vật lý hay trí tuệ nhân tạo, các phép chia cho số gần $0$ luôn cần cơ chế kiểm soát giới hạn (như làm mượt hàm $\frac{\sin x}{x}$ tại $x = 0$) để tránh lỗi tràn số (`NaN`).

---
title: "Lý thuyết Nhóm & Đêm định mệnh của Évariste Galois (Group Theory)"
subtitle: "Bản thảo viết vội dưới ánh nến đêm trước trận đấu súng năm 20 tuổi đã vĩnh viễn thay đổi đại số hiện đại"
description: "Câu chuyện bi tráng về Abel và Galois, hành trình đi tìm công thức nghiệm cho phương trình bậc năm và sự ra đời của Lý thuyết Nhóm — ngôn ngữ toán học của sự đối xứng."
level: "university"
era: "1770 – 1832"
mathematician: "Niels Henrik Abel & Évariste Galois"
categoryId: "math-uni-linear-algebra"
difficulty: 3
sortOrder: 2
tags:
  - "lý thuyết nhóm"
  - "đối xứng"
  - "Galois"
  - "Abel"
  - "đại số trừu tượng"
  - "phương trình bậc năm"
---

:::story Bức thư tuyệt mệnh bên ánh nến đêm 29 tháng 5
Đêm 29 tháng 5 năm 1832 tại Paris, trong căn phòng tĩnh lặng chỉ có ánh nến lập lòe, chàng thanh niên 20 tuổi Évariste Galois ngồi cúi gập người bên bàn viết. Sáng sớm hôm sau, cậu phải bước vào một cuộc đấu súng tay đôi vì danh dự và những rắc rối chính trị — một cuộc quyết đấu mà cậu linh cảm mình khó lòng sống sót. Trong tuyệt vọng và chạy đua với bình minh, Galois gấp rút chỉnh sửa các bản thảo bị Viện Hàn lâm Khoa học Pháp từ chối trước đó và viết bức thư gửi người bạn thân Auguste Chevalier, tóm tắt toàn bộ khám phá vĩ đại nhất đời mình. Ở lề trang giấy, cậu nguệch ngoạc dòng chữ ám ảnh: *"Je n'ai pas le temps"* — *"Tôi không còn thời gian nữa."*

Sáng 30 tháng 5, phát súng xuyên qua bụng khiến Galois gục xuống bên hồ nước vùng Gentilly; cậu qua đời ngày hôm sau ở tuổi đôi mươi. Nhưng bức thư đêm hôm ấy không hề chìm vào quên lãng. Mười bốn năm sau (1846), nhà toán học Joseph Liouville công bố các bản thảo của Galois và kinh ngạc nhận ra: chàng trai trẻ ấy đã giải quyết trọn vẹn bài toán làm điên đảo các bộ óc vĩ đại suốt ba trăm năm — **tại sao phương trình bậc hai, bậc ba, bậc bốn đều có công thức nghiệm bằng căn thức, nhưng phương trình bậc năm trở lên thì không?** Để trả lời câu hỏi đó, Galois đã khai sinh ra một nhánh toán học hoàn toàn mới: **Lý thuyết Nhóm (Group Theory)**.
:::

:::mathematician Évariste Galois | 1811–1832 • Pháp
Sinh ra ở ngoại ô Paris trong gia đình trí thức ủng hộ tư tưởng cộng hòa, Galois bộc lộ thiên tài toán học khác thường từ năm 16 tuổi khi đọc liền mạch các kiệt tác của Legendre và Lagrange. Tuy nhiên, cuộc đời cậu là chuỗi bi kịch nối tiếp: trượt kỳ thi vào Trường Bách khoa danh tiếng École Polytechnique hai lần vì từ chối giải thích những bước nhảy tư duy "hiển nhiên", hai lần bị bắt giam vì tham gia phong trào sinh viên cách mạng, và các công trình gửi lên Viện Hàn lâm bị thất lạc hoặc đánh giá là "chưa đủ rõ ràng". Chỉ sau khi qua đời, Galois mới được tôn vinh là một trong những kiến trúc sư vĩ đại nhất của đại số hiện đại.
:::

:::timeline Dòng thời gian lịch sử
- **1770** — Joseph-Louis Lagrange công bố công trình nghiên cứu các hoán vị nghiệm của phương trình đa thức, hé lộ mối liên hệ ẩn giấu giữa tính giải được của phương trình và cấu trúc hoán vị.
- **1799** — Paolo Ruffini tại Ý đưa ra chứng minh đầu tiên (dù còn một lỗ hổng nhỏ) cho thấy phương trình bậc năm tổng quát không giải được bằng căn thức.
- **1824** — Nhà toán học Na Uy 22 tuổi Niels Henrik Abel tự bỏ tiền in cuốn tiểu luận 6 trang chứng minh chặt chẽ **Định lý Abel–Ruffini**, khép lại giấc mơ tìm công thức nghiệm bậc năm tổng quát.
- **1830–1832** — Évariste Galois phát hiện điều kiện cần và đủ để *bất kỳ* phương trình đa thức nào giải được bằng căn thức, đặt nền móng cho khái niệm **nhóm (group)** và **nhóm con chuẩn tắc (normal subgroup)**.
- **1846** — Joseph Liouville biên tập và xuất bản di cảo của Galois trên tạp chí *Journal de Mathématiques Pures et Appliquées*, mở ra kỷ nguyên Đại số Trừu tượng (Abstract Algebra).
- **1872** — Felix Klein đề xuất Chương trình Erlangen, dùng Lý thuyết Nhóm để thống nhất toàn bộ các hình học khác nhau thông qua các nhóm phép biến đổi đối xứng.
:::

## Hiểu bản chất thật đơn giản

Khoan hãy nghĩ đến những phương trình đại số phức tạp. Hãy nhìn xuống chiếc đồng hồ hoặc một tấm bìa hình vuông trên bàn của bạn. Nếu bạn nhắm mắt lại, ai đó xoay tấm bìa hình vuông theo chiều kim đồng hồ một góc $90^\circ$, rồi bạn mở mắt ra — hình vuông trông **y hệt như chưa hề có gì xảy ra**. Các đỉnh đã đổi chỗ cho nhau, nhưng tổng thể hình dạng vẫn bảo toàn. Ta gọi đó là một **phép đối xứng (symmetry)**.

Khi bạn thực hiện liên tiếp hai phép đối xứng (chẳng hạn xoay $90^\circ$ rồi xoay tiếp $180^\circ$), kết quả vẫn là một phép đối xứng của hình vuông (xoay $270^\circ$). Luôn có một phép "đứng yên" (xoay $0^\circ$), và mọi phép xoay đều có phép "quay ngược lại" để đưa hình vuông về trạng thái ban đầu.

Đó chính xác là tinh thần của **Lý thuyết Nhóm**: nó không quan tâm các đối tượng bên trong là con số, ma trận, phép xoay không gian hay các nghiệm của một phương trình đa thức. Nó chỉ quan tâm đến **luật chơi của sự kết hợp và đối xứng**.

Vậy chuyện này liên quan gì đến phương trình bậc năm? Galois nhận ra một bí mật phi thường: mỗi phương trình đa thức đều sở hữu một **"nhóm đối xứng của các nghiệm"** (ngày nay gọi là **Nhóm Galois**), gồm các cách hoán đổi vị trí những nghiệm sao cho mọi quan hệ đại số giữa chúng vẫn được giữ nguyên.
- Với phương trình bậc 2, 3, 4, nhóm đối xứng của chúng đủ "hiền lành" (có thể phân rã từng lớp thành các phép toán đơn giản gọi là **nhóm giải được — solvable group**), nên ta luôn bóc tách được nghiệm bằng các phép cộng, trừ, nhân, chia và khai căn.
- Nhưng từ bậc 5 trở lên, cấu trúc hoán vị của 5 phần tử (nhóm thay phiên $A_5$ gồm 60 phép đối xứng, giống hệt nhóm đối xứng của khối 20 mặt đều icosahedron) trở nên "bện chặt" không thể tách nhỏ hơn được nữa! Sự bất khả phân đó là bức tường toán học vĩnh viễn ngăn cản mọi công thức căn thức tổng quát.

:::visual square-symmetry-group | Đối xứng của hình vuông và bảng Cayley
Bấm các phép xoay hoặc lật để xem hình vuông biến đổi và ô tương ứng trong bảng Cayley sáng lên.
:::

:::theorem Định nghĩa Nhóm (Group) và Điều kiện Đối xứng
Một tập hợp khác rỗng $G$ đi kèm một phép toán hai ngôi $*$ (ký hiệu $a * b$) được gọi là một **nhóm (group)** nếu thỏa mãn đủ 4 tiên đề sau:

1. **Tính đóng (Closure):** Với mọi $a, b \in G$, kết quả $a * b \in G$.
2. **Tính kết hợp (Associativity):** Với mọi $a, b, c \in G$:
$$(a * b) * c = a * (b * c)$$
3. **Phần tử đơn vị (Identity):** Tồn tại $e \in G$ sao cho với mọi $a \in G$:
$$a * e = e * a = a$$
4. **Phần tử nghịch đảo (Inverse):** Với mỗi $a \in G$, tồn tại $a^{-1} \in G$ sao cho:
$$a * a^{-1} = a^{-1} * a = e$$

Nếu phép toán thỏa mãn thêm tính giao hoán $a * b = b * a$ với mọi $a, b \in G$, ta gọi $G$ là **nhóm giao hoán (Abelian group)** — đặt tên nhằm vinh danh Niels Henrik Abel.

**Định lý Galois:** Một phương trình đa thức $P(x) = 0$ trên trường $\mathbb{Q}$ giải được bằng căn thức khi và chỉ khi **nhóm Galois** $G = \operatorname{Gal}(P)$ là một **nhóm giải được (solvable group)** — tức tồn tại chuỗi nhóm con chuẩn tắc lồng nhau có các nhóm thương $G_i / G_{i+1}$ đều là nhóm Abel:

$$\{e\} = G_k \trianglelefteq G_{k-1} \trianglelefteq \cdots \trianglelefteq G_1 \trianglelefteq G_0 = G$$

Vì nhóm đối xứng $S_n$ không giải được khi $n \ge 5$, phương trình bậc $5$ tổng quát không có công thức nghiệm bằng căn thức.
:::

:::example Kiểm tra 4 tiên đề nhóm với phép xoay hình vuông $\mathbb{Z}/4\mathbb{Z}$
Xét tập hợp $G = \{r_0, r_1, r_2, r_3\}$ gồm 4 phép xoay một hình vuông quanh tâm theo chiều kim đồng hồ:
- $r_0$: xoay $0^\circ$ (giữ nguyên)
- $r_1$: xoay $90^\circ$
- $r_2$: xoay $180^\circ$
- $r_3$: xoay $270^\circ$

Định nghĩa phép toán $r_i * r_j$ là thực hiện phép xoay $r_i$ rồi xoay tiếp $r_j$. Vì xoay $360^\circ$ trở về vị trí cũ, quy luật kết hợp chính là phép cộng theo mô-đun $4$: $r_i * r_j = r_{(i + j) \bmod 4}$.

**Bước 1: Lập bảng Cayley (bảng nhân của nhóm).**

| $*$ | $r_0$ | $r_1$ | $r_2$ | $r_3$ |
| :--- | :---: | :---: | :---: | :---: |
| **$r_0$** | $r_0$ | $r_1$ | $r_2$ | $r_3$ |
| **$r_1$** | $r_1$ | $r_2$ | $r_3$ | $r_0$ |
| **$r_2$** | $r_2$ | $r_3$ | $r_0$ | $r_1$ |
| **$r_3$** | $r_3$ | $r_0$ | $r_1$ | $r_2$ |

**Bước 2: Kiểm chứng 4 tiên đề nhóm.**
1. **Tính đóng:** Mọi ô trong bảng kết quả đều là một trong bốn phần tử $\{r_0, r_1, r_2, r_3\}$.
2. **Tính kết hợp:** Phép cộng đồng dư mô-đun $4$ luôn có tính kết hợp: $((i+j)+k) \bmod 4 = (i+(j+k)) \bmod 4$.
3. **Phần tử đơn vị:** Hàng đầu tiên và cột đầu tiên giữ nguyên mọi phần tử, nên $e = r_0$ là phần tử đơn vị.
4. **Phần tử nghịch đảo:** Quan sát nơi $r_0$ xuất hiện trong mỗi hàng:
   - Nghịch đảo của $r_0$ là $r_0$ ($0 + 0 \equiv 0 \pmod 4$).
   - Nghịch đảo của $r_1$ là $r_3$ ($90^\circ + 270^\circ = 360^\circ$).
   - Nghịch đảo của $r_2$ là $r_2$ ($180^\circ + 180^\circ = 360^\circ$).
   - Nghịch đảo của $r_3$ là $r_1$ ($270^\circ + 90^\circ = 360^\circ$).

Hơn nữa, bảng đối xứng qua đường chéo chính nên $(G, *)$ là một **nhóm Abel** đẳng cấu với nhóm cộng $\mathbb{Z}/4\mathbb{Z}$. Tuy nhiên, nếu ta bổ sung thêm các phép **lật đối xứng** qua trục của hình vuông (tạo thành nhóm nhị diện $D_4$ gồm 8 phần tử), thứ tự thao tác sẽ làm thay đổi kết quả — tạo ra một **nhóm không giao hoán (non-Abelian group)**!
:::

:::diagram ex-group-cayley | Bảng Cayley của nhóm xoay Z/4Z: mỗi hàng và mỗi cột chứa đủ r₀, r₁, r₂, r₃ đúng một lần.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Từ một câu hỏi thuần túy về nghiệm đa thức, Lý thuyết Nhóm đã trở thành bộ khung ẩn sau khoa học và công nghệ hiện đại:

- **Vật lý hạt & Mô hình Chuẩn:** Ba lực cơ bản (điện từ, tương tác yếu, tương tác mạnh) được mô tả bằng các nhóm đối xứng liên tục (nhóm Lie) $U(1) \times SU(2) \times SU(3)$. Sự tồn tại của hạt Higgs hay các hạt quark từng được dự đoán thuần túy nhờ tính đối xứng nhóm trước khi máy gia tốc tìm thấy chúng!
- **Mật mã học & An ninh mạng:** Mọi giao dịch ngân hàng, mã hóa HTTPS và chữ ký số (RSA, Diffie–Hellman, Elliptic Curve Cryptography) đều dựa trên độ khó của bài toán tìm lũy thừa ngược trong các nhóm hữu hạn lớn như $(\mathbb{Z}/p\mathbb{Z})^\times$ hoặc nhóm điểm trên đường cong elliptic.
- **Hóa học tinh thể & Khối Rubik:** Phân loại 230 nhóm không gian tinh thể trong tự nhiên, dự đoán phổ dao động phân tử, hay chứng minh số bước tối đa giải khối Rubik $3 \times 3 \times 3$ là 20 ("God's Number") đều là chiến thắng của Lý thuyết Nhóm.

Để kết nối thêm mạch kiến thức đại số và lịch sử giải phương trình, hãy đọc tiếp:
- [Số phức & Canh bạc của Cardano](/math/thpt/complex-numbers-and-cardano) — câu chuyện đầy kịch tính về công thức nghiệm bậc ba, bậc bốn trước khi Abel và Galois tìm ra giới hạn ở bậc năm.
- [Ma trận & Trị riêng: Ngôn ngữ của Không gian và AI](/math/university/linear-algebra-matrices-eigenvalues) — các ma trận khả nghịch chính là biểu diễn cụ thể sống động nhất của một nhóm (nhóm tuyến tính tổng quát $GL_n$).
- [Chuỗi & Biến đổi Fourier](/math/university/fourier-analysis) — nơi phép phân tích tần số thực chất là Lý thuyết Nhóm ứng dụng trên nhóm tròn hoặc nhóm tuần hoàn.

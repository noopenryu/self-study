---
title: "Lý thuyết Đồ thị & Bảy cây cầu Königsberg (Graph Theory)"
subtitle: "Một trò tiêu khiển cuối tuần của người dân Phổ năm 1736 trở thành nền móng cho GPS, Internet và mạng xã hội"
description: "Từ câu đố đi dạo qua 7 cây cầu ở Königsberg của Leonhard Euler đến thuật toán tìm đường ngắn nhất của Edsger Dijkstra — hành trình ra đời của Lý thuyết Đồ thị."
level: "university"
era: "1736 – 1959"
mathematician: "Leonhard Euler & Edsger Dijkstra"
categoryId: "math-uni-analysis-discrete"
difficulty: 2
sortOrder: 2
tags:
  - "lý thuyết đồ thị"
  - "Euler"
  - "Königsberg"
  - "chu trình Euler"
  - "Dijkstra"
  - "toán rời rạc"
---

:::story Cuộc dạo chơi Chủ nhật bất khả thi bên dòng sông Pregel
Vào đầu thế kỷ XVIII, người dân thành phố Königsberg thuộc Vương quốc Phổ (nay là Kaliningrad, Nga) có một trò tiêu khiển đầy thách thức vào mỗi buổi chiều Chủ nhật. Thành phố của họ được dòng sông Pregel chia làm bốn vùng đất: hai bờ Bắc – Nam và hai hòn đảo lớn Kneiphof và Lomse nằm giữa dòng, được nối với nhau bằng đúng **bảy cây cầu gỗ**. Mọi người truyền tai nhau một câu đố tưởng chừng đơn giản: *Liệu có thể đi dạo một vòng quanh thành phố sao cho bước qua mỗi cây cầu đúng một lần duy nhất rồi quay về điểm xuất phát (hoặc thậm chí kết thúc ở một nơi khác) hay không?*

Nhiều người thử đi bộ ròng rã nhiều tuần nhưng đều thất bại. Tin đồn về câu đố kỳ lạ ấy bay đến tai **Leonhard Euler**, nhà toán học Thụy Sĩ đang làm việc tại Viện Hàn lâm St. Petersburg. Ban đầu, Euler tỏ ra khá dửng dưng vì cho rằng câu đố này chẳng thuộc về hình học đo đạc thông thường — nó không liên quan đến độ dài cây cầu, diện tích hòn đảo hay góc nghiêng của bờ sông. Thế nhưng khi bắt tay phân tích vào năm 1735–1736, Euler nhận ra ẩn sau trò chơi đường phố kia là một nhánh toán học hoàn toàn mới mẻ mà Leibniz từng gọi là *geometria situs* (hình học của vị trí). Chỉ bằng vài nét lập luận sắc bén, Euler không chỉ giải dứt điểm câu đố Königsberg mà còn khai sinh ra cả **Lý thuyết Đồ thị (Graph Theory)** lẫn **Tô-pô học (Topology)**.
:::

:::mathematician Leonhard Euler | 1707–1783 • Thụy Sĩ (làm việc tại Nga & Phổ)
Được mệnh danh là "Mozart của toán học", Leonhard Euler là nhà toán học viết nhiều công trình nhất lịch sử với hơn 850 bài báo và sách trải rộng từ giải tích, số học, cơ học đến thiên văn. Ngay cả khi mất hoàn toàn thị lực trong 17 năm cuối đời, ông vẫn đọc nhẩm trong đầu các phép tính phức tạp để thư ký chép lại, cho ra đời gần một nửa tổng số công trình của mình. Ký hiệu hàm số $f(x)$, số $e$, đơn vị ảo $i$, ký hiệu tổng $\Sigma$ và khái niệm đồ thị ngày nay đều mang dấu ấn của Euler.
:::

:::timeline Dòng thời gian lịch sử
- **1736** — Leonhard Euler trình bày bài báo *Solutio problematis ad geometriam situs pertinentis* giải quyết bài toán Bảy cây cầu Königsberg, đánh dấu ngày khai sinh Lý thuyết Đồ thị.
- **1857** — Nhà toán học Ireland William Rowan Hamilton sáng tạo trò chơi Icosian trên khối thập nhị diện, khai sinh bài toán **Chu trình Hamilton (Hamiltonian Cycle)** — đi qua mỗi *đỉnh* đúng một lần.
- **1873** — Carl Hierholzer chứng minh điều kiện đủ hoàn chỉnh cho sự tồn tại chu trình Euler (công trình được công bố sau khi ông qua đời).
- **1936** — Nhà toán học Hungary Dénes Kőnig xuất bản cuốn sách giáo khoa đầu tiên hệ thống hóa toàn bộ Lý thuyết Đồ thị.
- **1956–1959** — Nhà khoa học máy tính Hà Lan **Edsger Dijkstra** nghĩ ra thuật toán tìm đường đi ngắn nhất chỉ trong 20 phút ngồi uống cà phê ở Amsterdam (công bố năm 1959).
:::

## Hiểu bản chất thật đơn giản

Thiên tài của Euler nằm ở nghệ thuật **trừu tượng hóa (abstraction)**: biết bỏ qua những chi tiết thừa thãi để chỉ giữ lại phần cốt lõi. Khi nhìn bản đồ Königsberg, ông vứt bỏ hình dáng uốn lượn của dòng sông, chiều dài cây cầu hay những con phố quanh co. Trong mắt Euler:
- Mỗi vùng đất liền hay hòn đảo chỉ là một **đỉnh (vertex / node)**.
- Mỗi cây cầu nối hai vùng đất là một **cạnh (edge)** nối hai đỉnh tương ứng.

Bức tranh hỗn độn của thành phố lập tức biến thành một **đồ thị (graph)** đơn giản chỉ có 4 đỉnh và 7 cạnh!

Bây giờ hãy nghĩ như một người đi bộ. Mỗi khi bạn đi ngang qua một vùng đất *trung gian* (không phải điểm xuất phát đầu tiên và cũng không phải điểm dừng cuối cùng), bạn **phải bước vào bằng một cây cầu và bước ra bằng một cây cầu khác**. Nói cách khác, mỗi lần ghé thăm vùng đất trung gian sẽ "tiêu tốn" đúng $2$ cây cầu (một vào, một ra) gắn với vùng đất đó!

Từ nhận xét mộc mạc này, toàn bộ bí mật lập tức lộ diện. Gọi **bậc (degree)** của một đỉnh — ký hiệu $\deg(v)$ — là số lượng cây cầu nối vào đỉnh $v$:
- Mọi đỉnh trung gian bắt buộc phải có **bậc chẵn**, vì các cây cầu gắn vào nó phải ghép thành từng cặp "vào – ra".
- Chỉ có hai đỉnh được phép có **bậc lẻ**: đỉnh xuất phát (có thêm 1 lượt "ra" ban đầu) và đỉnh kết thúc (có thêm 1 lượt "vào" cuối cùng). Nếu bạn muốn đi một vòng khép kín quay về đúng chỗ cũ, thì **tất cả các đỉnh đều phải có bậc chẵn**!

:::visual konigsberg-interactive | Thử đi qua bảy cây cầu
Chạm vào từng cây cầu để đi qua nó, xem bậc các đỉnh, và bật nút thêm cây cầu thứ 8 để thấy câu đố trở nên giải được.
:::

:::theorem Bổ đề Bắt tay và Định lý Euler về Đường đi Euler
Cho một đa đồ thị vô hướng $G = (V, E)$ gồm tập đỉnh $V$ và tập cạnh $E$, với $\deg(v)$ là bậc của đỉnh $v$.

1. **Bổ đề Bắt tay (Handshaking Lemma):** Vì mỗi cạnh đóng góp đúng $2$ đầu mút vào tổng số bậc, tổng bậc của mọi đỉnh luôn là một số chẵn bằng hai lần số cạnh:

$$\sum_{v \in V} \deg(v) = 2|E|$$

Hệ quả trực tiếp là trong bất kỳ đồ thị nào, số đỉnh có bậc lẻ luôn là một số chẵn.

2. **Định lý Euler (Eulerian Path & Circuit):** Cho $G$ là một đồ thị liên thông (có ít nhất một cạnh):
   - $G$ có **chu trình Euler (Eulerian circuit)** — đi qua mỗi cạnh đúng một lần và quay về đỉnh đầu — khi và chỉ khi **mọi đỉnh đều có bậc chẵn**.
   - $G$ có **đường đi Euler (Eulerian path)** — đi qua mỗi cạnh đúng một lần nhưng điểm đầu và điểm cuối khác nhau — khi và chỉ khi $G$ có **đúng $2$ đỉnh bậc lẻ** (và đó chính là hai đầu mút bắt buộc của hành trình).
:::

:::example Kiểm tra Bảy cây cầu Königsberg — và một phép thử "cứu vãn"
Hãy áp dụng định lý của Euler trực tiếp lên bản đồ thành phố Königsberg với 4 vùng đất: Đảo lớn $A$ (Kneiphof), Bờ Bắc $B$, Bờ Nam $C$ và Đảo nhỏ $D$ (Lomse).

**Bước 1: Đếm bậc của từng đỉnh dựa trên 7 cây cầu.**
- Đảo $A$ nối với Bờ Bắc $B$ bằng $2$ cầu, nối với Bờ Nam $C$ bằng $2$ cầu, và nối với Đảo $D$ bằng $1$ cầu:
  $$\deg(A) = 2 + 2 + 1 = 5 \quad (\text{bậc lẻ})$$
- Bờ Bắc $B$ nối với Đảo $A$ ($2$ cầu) và Đảo $D$ ($1$ cầu):
  $$\deg(B) = 2 + 1 = 3 \quad (\text{bậc lẻ})$$
- Bờ Nam $C$ nối với Đảo $A$ ($2$ cầu) và Đảo $D$ ($1$ cầu):
  $$\deg(C) = 2 + 1 = 3 \quad (\text{bậc lẻ})$$
- Đảo nhỏ $D$ nối với $A, B, C$ mỗi nơi $1$ cầu:
  $$\deg(D) = 1 + 1 + 1 = 3 \quad (\text{bậc lẻ})$$

Kiểm tra nhanh theo Bổ đề Bắt tay: $5 + 3 + 3 + 3 = 14 = 2 \times 7$. Chính xác!

**Bước 2: Kết luận theo Định lý Euler.**
Thành phố Königsberg có tới **$4$ đỉnh bậc lẻ** ($4 > 2$). Dù chọn xuất phát từ đâu, bạn cũng chắc chắn bị kẹt trước khi đi hết cả 7 cây cầu. Câu đố là **bất khả thi**.

**Bước 3: Thử xây thêm một cây cầu thứ 8!**
Điều gì xảy ra nếu thị trưởng thành phố cho xây thêm đúng $1$ cây cầu nối trực tiếp Bờ Bắc $B$ với Bờ Nam $C$? Khi đó:
- $\deg(B)$ tăng từ $3$ lên $4$ (chẵn).
- $\deg(C)$ tăng từ $3$ lên $4$ (chẵn).
- Chỉ còn lại đúng $2$ đỉnh bậc lẻ là $\deg(A) = 5$ và $\deg(D) = 3$.

Lúc này, theo Định lý Euler, bài toán bỗng trở nên **giải được**: người dân có thể đi qua tất cả $8$ cây cầu mỗi cầu đúng một lần, miễn là họ bắt đầu từ một hòn đảo ($A$ hoặc $D$) và kết thúc ở hòn đảo còn lại!
:::

:::diagram ex-graph-abstraction | Königsberg thành đồ thị: bậc A = 5, B = C = D = 3, tổng 14 = 2 × 7 nên có 4 đỉnh bậc lẻ.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Hai thế kỷ sau cuộc dạo chơi ở Königsberg, toàn bộ hạ tầng số của nhân loại thực chất đang vận hành trên những đồ thị khổng lồ:

- **Bản đồ GPS & Định tuyến Internet:** Khi Google Maps tìm lộ trình nhanh nhất từ nhà đến trường, bản đồ giao thông được mô hình hóa thành đồ thị có trọng số (thời gian di chuyển trên mỗi đoạn đường) và giải bằng **Thuật toán Dijkstra** hoặc biến thể A*. Tương tự, các gói dữ liệu Internet tìm đường qua hàng triệu bộ định tuyến (router) dựa trên các giao thức đường đi ngắn nhất.
- **Mạng xã hội & Hệ thống gợi ý:** Hàng tỷ người dùng Facebook, LinkedIn hay sản phẩm thương mại điện tử tạo thành đồ thị quan hệ cực lớn, nơi các thuật toán phát hiện cộng đồng (community detection) và gợi ý kết bạn hoạt động dựa trên cấu trúc láng giềng chung.
- **Tin sinh học & Lắp ráp hệ gen:** Để đọc trọn vẹn bộ gen DNA dài hàng tỷ cặp bazơ, máy giải trình tự chỉ đọc được hàng triệu mảnh ngắn chồng lấn lên nhau. Việc ghép nối các mảnh ngắn ấy thành chuỗi DNA hoàn chỉnh thực chất chính là bài toán tìm **đường đi Euler** trên đồ thị De Bruijn!

Nếu bạn muốn tự tay cài đặt những thuật toán đồ thị kinh điển bằng code C++, hãy xem ngay các bài viết chuyên sâu tiếp theo:
- [Khái niệm cơ bản về Đồ thị (Graph)](/algo/graph-theory/graph) — cách biểu diễn đồ thị bằng danh sách kề và ma trận kề trong bộ nhớ máy tính.
- [Chu trình Euler (Euler Cycle)](/algo/graph-theory/euler-cycle) — thuật toán Hierholzer tìm chu trình Euler chỉ trong thời gian tuyến tính $O(|V| + |E|)$.
- [Đường đi ngắn nhất (Shortest Path)](/algo/graph-theory/shortest-path) — từ thuật toán Dijkstra, Bellman–Ford đến Floyd–Warshall.
- [Ma trận & Trị riêng](/math/university/linear-algebra-matrices-eigenvalues) — cách đại số tuyến tính biến đồ thị thành ma trận kề để phân tích mạng lưới và xếp hạng trang web.

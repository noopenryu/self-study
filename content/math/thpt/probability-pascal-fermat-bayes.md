---
title: "Xác suất & Định lý Bayes: Từ bàn súc sắc đến AI (Probability)"
subtitle: "Một lá thư năm 1654 về ván bài bỏ dở giữa Blaise Pascal và Pierre de Fermat đã khai sinh khoa học dự đoán tương lai"
description: "Hành trình từ bài toán chia tiền cược dang dở của Pascal và Fermat đến định lý cập nhật niềm tin của Thomas Bayes — trái tim của y học, lọc thư rác và AI hiện đại."
level: "thpt"
era: "1654 – 1763"
mathematician: "Blaise Pascal, Pierre de Fermat & Thomas Bayes"
categoryId: "math-thpt-calculus-prob"
difficulty: 2
sortOrder: 5
tags:
  - "xác suất"
  - "định lý Bayes"
  - "Blaise Pascal"
  - "Pierre de Fermat"
  - "Thomas Bayes"
  - "trí tuệ nhân tạo"
---

:::story Lá thư mùa hè về ván bài bỏ dở
Mùa hè năm 1654, một quý tộc sành chơi người Pháp tên là Chevalier de Méré tìm đến nhà toán học thiên tài **Blaise Pascal** với một câu hỏi hóc búa trên bàn cược (bài toán *Problem of Points*): Hai người chơi A và B góp mỗi người $50$ đồng vàng vào một quỹ thưởng $100$ đồng, thỏa thuận ai thắng trước $3$ ván (mỗi ván cơ hội công bằng $50\text{–}50$) sẽ ôm trọn giải. Thế nhưng khi A đang dẫn trước $2\text{–}1$, trận đấu buộc phải dừng đột ngột. Vậy số tiền $100$ đồng phải chia thế nào cho công bằng?

Nhiều người đề xuất chia theo tỉ số hiện tại $2:1$ (tức $66{,}7$ đồng cho A và $33{,}3$ đồng cho B). Pascal linh cảm cách đó sai hoàn toàn, bèn viết thư trao đổi với thẩm phán kiêm nhà toán học lừng danh ở Toulouse là **Pierre de Fermat**. Cả hai nhận ra rằng phần chia công bằng không phụ thuộc vào *quá khứ đã thắng mấy ván*, mà phụ thuộc vào **xác suất thắng nếu ván đấu tiếp tục diễn ra trong tương lai**! Chỉ cần tối đa $2$ ván nữa: trong $4$ kịch bản đồng khả năng (A–A, A–B, B–A, B–B), chỉ có duy nhất một kịch bản B thắng cả $2$ ván liên tiếp để lội ngược dòng; $3$ kịch bản còn lại A đều thắng chung cuộc! Vậy tiền phải chia theo tỉ lệ $3:1$ ($75$ đồng cho A, $25$ đồng cho B). Chuỗi thư năm 1654 ấy đã chính thức khai sinh **Lý thuyết Xác suất**.
:::

:::mathematician Blaise Pascal, Pierre de Fermat & Thomas Bayes | 1623–1662 • 1607–1665 (Pháp) • 1701–1761 (Anh)
**Blaise Pascal** là thần đồng toán học và vật lý Pháp — năm 16 tuổi viết định lý hình học xạ ảnh, năm 19 tuổi chế tạo máy tính cơ học Pascaline. **Pierre de Fermat** là thẩm phán tại Toulouse nhưng giải toán như một "nghiệp dư vĩ đại", đặt nền móng cho lý thuyết số và giải tích. Hơn một thế kỷ sau, mục sư người Anh **Thomas Bayes** đặt ra câu hỏi ngược lại: làm sao điều chỉnh xác suất khi có thêm bằng chứng mới — đặt viên gạch cho thống kê Bayes ngày nay.
:::

:::timeline Dòng thời gian lịch sử
- **1654** — Pascal và Fermat trao đổi loạt thư giải quyết "bài toán chia điểm" cho Chevalier de Méré, thiết lập khái niệm kỳ vọng toán học và không gian mẫu.
- **1657** — Christiaan Huygens xuất bản *De ratiociniis in ludo aleae*, cuốn sách giáo khoa in ấn đầu tiên về lý thuyết xác suất.
- **1713** — Tác phẩm *Ars Conjectandi* của Jacob Bernoulli được xuất bản sau khi ông mất, chứng minh Luật số lớn (Law of Large Numbers).
- **1763** — Hai năm sau khi mục sư Thomas Bayes qua đời, người bạn Richard Price công bố bài luận *An Essay towards solving a Problem in the Doctrine of Chances*, giới thiệu tư duy xác suất điều kiện ngược.
- **1812** — Pierre-Simon Laplace xuất bản *Théorie analytique des probabilités*, viết công thức Định lý Bayes dưới dạng đại số hiện đại và áp dụng vào thiên văn, dân số học.
- **1933** — Nhà toán học Liên Xô Andrey Kolmogorov tiên đề hóa lý thuyết xác suất bằng lý thuyết độ đo, biến xác suất thành ngành toán học chặt chẽ tuyệt đối.
:::

## Hiểu bản chất thật đơn giản

Rất nhiều người thấy xác suất khó vì hay nhầm lẫn hai chiều suy luận:
- **Xác suất xuôi (Pascal & Fermat):** Bạn biết trước quy luật của đồng xu hoặc súc sắc (ví dụ: đồng xu cân đối), và bạn dự đoán khả năng xuất hiện mặt ngửa ở các lần tung sắp tới.
- **Xác suất ngược (Thomas Bayes):** Bạn *không biết chắc* chuyện gì đang xảy ra bên trong (ví dụ: bệnh nhân có thực sự mắc bệnh không, hay email kia có phải thư rác không), nhưng bạn quan sát thấy một **dấu hiệu bên ngoài** (xét nghiệm dương tính, hoặc email chứa chữ "trúng thưởng"). Câu hỏi đặt ra là: *Dấu hiệu mới này làm thay đổi niềm tin ban đầu của ta mạnh đến mức nào?*

:::visual bayes-population-grid | Lưới 1000 người và Định lý Bayes
Kéo các thanh trượt tỉ lệ mắc bệnh, độ nhạy, độ đặc hiệu để so sánh dương tính thật với dương tính giả.
:::

Bí mật của **Định lý Bayes** là một nguyên tắc sinh tồn cực kỳ thông minh: **Đừng bao giờ đánh giá bằng chứng mới mà quên mất tỉ lệ nền ban đầu (Base Rate)!**

Hãy tưởng tượng bạn nhìn thấy một người đội mũ bảo hiểm và mặc áo phản quang. Khả năng người đó là công nhân xây dựng khá cao, nhưng nếu bạn đang đứng ngay trong một giải đua xe đạp chuyên nghiệp, tỉ lệ nền nói với bạn rằng họ nhiều khả năng là vận động viên hơn! Định lý Bayes biến trực giác "cân nhắc cả tỉ lệ nền lẫn bằng chứng mới" thành một công thức tính toán chính xác đến từng phần trăm.

:::theorem Tiên đề Xác suất & Định lý Bayes
Trong một không gian mẫu $\Omega$ gồm các kết quả đồng khả năng, xác suất của biến cố $A$ và **xác suất có điều kiện** (Conditional Probability) của $A$ khi biết $B$ đã xảy ra ($P(B) > 0$) được định nghĩa là:

$$
P(A) = \frac{|A|}{|\Omega|}, \qquad P(A \mid B) = \frac{P(A \cap B)}{P(B)}
$$

Từ tính đối xứng $P(A \cap B) = P(B \cap A) = P(B \mid A) \cdot P(A)$, ta suy ra **Định lý Bayes** (Bayes' Theorem):

$$
P(A \mid B) = \frac{P(B \mid A) \cdot P(A)}{P(B)}
$$

Trong trường hợp xét nghiệm hay phân loại nhị phân (có $A$ hoặc không có $A$, ký hiệu $\overline{A}$), mẫu số $P(B)$ được khai triển theo **công thức xác suất toàn phần** (Law of Total Probability):

$$
P(B) = P(B \mid A) \cdot P(A) + P(B \mid \overline{A}) \cdot P(\overline{A})
$$

Ở đây: $P(A)$ là **tiên nghiệm** (Prior — niềm tin trước khi có bằng chứng), $P(B \mid A)$ là **khả năng hợp lý** (Likelihood), và $P(A \mid B)$ là **hậu nghiệm** (Posterior — niềm tin đã được cập nhật).
:::

:::example Ví dụ từng bước: Cái bẫy của xét nghiệm chính xác 99%
Một căn bệnh hiếm gặp chỉ ảnh hưởng tới $1\%$ dân số ($P(\text{Bệnh}) = 0{,}01$). Có một bộ xét nghiệm rất tốt:
- Nếu người bệnh đi khám, máy báo **Dương tính ($+$)** chính xác $99\%$ ($P(+ \mid \text{Bệnh}) = 0{,}99$).
- Nếu người khỏe mạnh đi khám, máy vẫn có xác suất báo nhầm (dương tính giả) là $5\%$ ($P(+ \mid \text{Khỏe}) = 0{,}05$).

Bạn đi khám ngẫu nhiên và nhận kết quả **Dương tính**. Nhiều người sẽ hoảng hốt nghĩ mình chắc chắn bị bệnh tới $99\%$. Hãy dùng Định lý Bayes để kiểm tra sự thật!

1. **Xác định các xác suất thành phần:**
   $$P(\text{Bệnh}) = 0{,}01 \implies P(\text{Khỏe}) = 1 - 0{,}01 = 0{,}99$$
   $$P(+ \mid \text{Bệnh}) = 0{,}99, \qquad P(+ \mid \text{Khỏe}) = 0{,}05$$
2. **Tính tổng xác suất nhận kết quả Dương tính $P(+)$ trên toàn dân số:**
   $$\begin{aligned}
   P(+) &= P(+ \mid \text{Bệnh})P(\text{Bệnh}) + P(+ \mid \text{Khỏe})P(\text{Khỏe}) \\
   &= (0{,}99 \times 0{,}01) + (0{,}05 \times 0{,}99) \\
   &= 0{,}0099 + 0{,}0495 = 0{,}0594
   \end{aligned}$$
3. **Cập nhật niềm tin theo Định lý Bayes:**
   $$P(\text{Bệnh} \mid +) = \frac{P(+ \mid \text{Bệnh}) \cdot P(\text{Bệnh})}{P(+)} = \frac{0{,}0099}{0{,}0594} = \frac{1}{6} \approx 16{,}67\%$$

Kết quả gây choáng váng: dù máy chính xác $99\%$, khả năng thực sự bạn mắc bệnh mới chỉ là **$16{,}67\%$**! Lý do là vì số người khỏe mạnh đông gấp $99$ lần số người bệnh, nên $5\%$ sai số trên đám đông khổng lồ ấy tạo ra số ca dương tính giả nhiều gấp $5$ lần số ca bệnh thật. Đó là lý do bác sĩ luôn yêu cầu xét nghiệm lần hai trước khi kết luận!
:::

:::diagram ex-bayes-tree | Cây Bayes: chỉ khoảng 16,67% dương tính là thật bệnh
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Từ một cuộc trao đổi thư tay về trò chơi may rủi, xác suất và Định lý Bayes đã trở thành bộ não của khoa học dữ liệu hiện đại:
- **Trí tuệ nhân tạo & Lọc thư rác:** Bộ lọc Naive Bayes quét từng từ khóa trong email để cập nhật xác suất đó là thư rác; xe tự lái liên tục dùng bộ lọc Bayes (Kalman Filter / Particle Filter) để ước lượng vị trí xe giữa làn đường nhiễu cảm biến.
- **Chẩn đoán Y khoa & Di truyền học:** Bác sĩ kết hợp tỉ lệ dịch tễ ban đầu với kết quả xét nghiệm và triệu chứng lâm sàng để đưa ra chẩn đoán chính xác và tránh điều trị oan.
- **Tài chính, Bảo hiểm & Tìm kiếm cứu nạn:** Năm 2009, đội tìm kiếm hộp đen chuyến bay Air France 447 dưới đáy Đại Tây Dương đã dùng mô phỏng Bayes để khoanh vùng và tìm thấy xác máy bay sau gần hai năm thất lạc.

Để tiếp tục hành trình khám phá xác suất, thống kê và giải tích:
- Xem cách hàng nghìn biến cố ngẫu nhiên cộng lại tạo nên đường cong hình chuông kỳ diệu trong [Định lý Giới hạn Trung tâm & Phân phối Chuẩn](/math/university/central-limit-theorem-and-normal-distribution).
- Tìm hiểu cách tính diện tích dưới các đường cong xác suất liên tục tại [Đạo hàm & Tích phân: Cuộc chiến Newton vs. Leibniz](/math/thpt/calculus-newton-leibniz).
- Khám phá cách logarit giúp AI đo lượng thông tin và tối ưu mô hình xác suất tại [Logarit — Phát minh kéo dài tuổi thọ nhà thiên văn](/math/thpt/logarithms-and-napier).

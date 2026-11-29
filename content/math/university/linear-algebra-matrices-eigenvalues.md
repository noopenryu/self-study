---
title: "Ma trận & Trị riêng: Ngôn ngữ của Không gian và AI (Linear Algebra)"
subtitle: "Từ bảng số giải hệ phương trình đời Hán đến trục xoay bí mật đằng sau Google PageRank và đồ họa 3D"
description: "Khám phá hành trình từ bảng que tính đời Hán đến ma trận Cayley, phép biến đổi tuyến tính, trị riêng (eigenvalues) và vector riêng (eigenvectors) — xương sống của đồ họa 3D và trí tuệ nhân tạo."
level: "university"
era: "~200 TCN – 1858"
mathematician: "Lưu Huy, Carl Friedrich Gauss & Arthur Cayley"
categoryId: "math-uni-linear-algebra"
difficulty: 3
sortOrder: 1
tags:
  - "đại số tuyến tính"
  - "ma trận"
  - "trị riêng"
  - "vector riêng"
  - "Gauss"
  - "Cayley"
---

:::story Bảng que tính trong cung đình nhà Hán và tiểu hành tinh mất tích
Khoảng hai nghìn năm trước, các quan lại phụ trách thu thuế và đo đạc ruộng đất thời Tây Hán (Trung Quốc) thường xuyên phải giải những bài toán hóc búa: ba loại lúa có sản lượng khác nhau được gộp thành nhiều bó để cân đo, làm sao biết chính xác mỗi bó từng loại nặng bao nhiêu? Thay vì viết chằng chịt chữ nghĩa, họ đặt những que tre lên một chiếc bàn chia ô vuông — mỗi cột đại diện cho một vụ thu hoạch, mỗi hàng là một loại lúa. Bằng cách nhân các cột với một số rồi trừ lẫn nhau cho đến khi chỉ còn một que đơn độc ở góc, họ tìm ra đáp án gọn ghẽ. Phương pháp đó được chép lại trong chương *Phương trình* (Fangcheng) của bộ *Cửu chương toán thuật* và được nhà toán học Lưu Huy chú giải rành mạch vào năm 263 sau Công nguyên.

Hơn một thiên niên kỷ rưỡi sau, vào đêm giao thừa bước sang thế kỷ XIX (ngày 1 tháng 1 năm 1801), nhà thiên văn Giuseppe Piazzi phát hiện ra tiểu hành tinh Ceres, nhưng chỉ quan sát được vài tuần trước khi nó lẩn khuất sau ánh sáng Mặt Trời. Cả châu Âu loay hoay tìm cách dự đoán quỹ đạo để bắt lại đốm sáng bé nhỏ ấy. Chàng trai 24 tuổi Carl Friedrich Gauss đã giải quyết bài toán bằng phương pháp bình phương tối thiểu (Least Squares), dẫn đến một hệ phương trình tuyến tính nhiều ẩn. Ông tái khám phá và hệ thống hóa quy trình khử ẩn giống hệt các học giả đời Hán năm xưa — thứ mà ngày nay sinh viên đại học gọi là phép khử Gauss (Gaussian Elimination). Nhờ tính toán của Gauss, các nhà thiên văn đã tìm lại đúng vị trí Ceres vào cuối năm đó, khiến giới khoa học châu Âu sửng sốt.
:::

:::mathematician Arthur Cayley | 1821–1895 • Vương quốc Anh
Sinh ra ở Richmond, London, Arthur Cayley từng hành nghề luật sư suốt 14 năm trước khi trở thành giáo sư toán học tại Đại học Cambridge. Trong thời gian làm luật sư, ông vẫn viết hàng trăm bài báo toán học xuất sắc. Năm 1858, trong công trình *A Memoir on the Theory of Matrices*, Cayley đã thực hiện bước nhảy vọt về tư duy: thay vì coi bảng số chỉ là công cụ ghi chép hệ số của hệ phương trình, ông xem cả **ma trận (matrix)** là một thực thể đại số độc lập có thể cộng, nhân và nghịch đảo như những con số thực sự.
:::

:::timeline Dòng thời gian lịch sử
- **~200 TCN – 263 SCN** — Bộ *Cửu chương toán thuật* (đời Hán) và phần chú giải của Lưu Huy giới thiệu cách giải hệ phương trình tuyến tính bằng bảng số đặt trên bàn tính que, bao gồm cả quy tắc thao tác với số âm và số dương.
- **1809** — Carl Friedrich Gauss công bố chi tiết thuật toán khử ẩn để giải hệ phương trình bình phương tối thiểu khi tính quỹ đạo thiên thể trong tác phẩm *Theoria motus corporum coelestium*.
- **1850** — Nhà toán học Anh James Joseph Sylvester lần đầu dùng thuật ngữ *matrix* (người mẹ, cái khuôn) để gọi mảng chữ nhật chứa các con số.
- **1858** — Arthur Cayley xây dựng đại số ma trận hoàn chỉnh và phát biểu Định lý Cayley–Hamilton: mọi ma trận vuông đều thỏa mãn phương trình đặc trưng của chính nó.
- **1904** — David Hilbert sử dụng thuật ngữ *Eigenwert* (giá trị riêng) trong nghiên cứu không gian hàm, đặt nền móng cho lý thuyết phổ (Spectral Theory) và cơ học lượng tử.
- **1998** — Larry Page và Sergey Brin dùng vector riêng lớn nhất của ma trận liên kết web để tạo ra thuật toán PageRank của Google.
:::

## Hiểu bản chất thật đơn giản

Ở phổ thông, ta thường học **ma trận (matrix)** như một bảng chữ nhật gồm các hàng và các cột chứa đầy số, và học thuộc quy tắc nhân hàng với cột khá khô khan. Nhưng nếu dừng ở đó, bạn đã bỏ lỡ bức tranh đẹp nhất: **một ma trận thực chất là một cỗ máy biến hình không gian (linear transformation)**.

Hãy tưởng tượng một tấm lưới ô vuông phẳng (không gian 2D) làm bằng cao su trong suốt. Trên đó có hai mũi tên chuẩn: $\mathbf{i} = (1, 0)$ chỉ sang phải và $\mathbf{j} = (0, 1)$ chỉ lên trên. Khi bạn kéo giãn, xoay tròn hoặc bóp méo tấm lưới cao su sao cho các đường thẳng vẫn thẳng, song song vẫn song song và gốc tọa độ đứng yên, toàn bộ phép biến đổi ấy được mã hóa trọn vẹn chỉ bằng nơi hai mũi tên chuẩn hạ cánh! Cột thứ nhất của ma trận $A$ chính là tọa độ mới của $\mathbf{i}$, và cột thứ hai là tọa độ mới của $\mathbf{j}$.

Bây giờ hãy hình dung một tình huống thú vị: khi bạn vặn xoay và kéo giãn tấm cao su đó, hầu hết mọi mũi tên (vector) vẽ trên tấm lưới đều bị đổi hướng xoay sang góc khác. Thế nhưng, thường vẫn có một vài hướng "bướng bỉnh" đặc biệt: các mũi tên nằm trên những phương này **không hề bị xoay chệch hướng**, chúng chỉ bị kéo dài ra hoặc co ngắn lại (hoặc đảo ngược 180 độ) dọc theo đúng trục ban đầu!

- Những mũi tên giữ nguyên phương bất biến ấy được gọi là **vector riêng (eigenvector)** — trong tiếng Đức, *eigen* nghĩa là "đặc trưng", "thuộc về chính nó".
- Tỷ lệ co giãn của mỗi vector riêng được gọi là **trị riêng (eigenvalue)** tương ứng.

Nắm được trị riêng và vector riêng giống như nhìn thấu "bộ khung xương" của phép biến đổi không gian: thay vì bối rối trước những con số pha trộn phức tạp, bạn tìm ra đúng các trục tự nhiên nơi hành động của ma trận trở nên cực kỳ đơn giản — chỉ là phép nhân với một con số.

:::visual matrix-eigen-transform | Ma trận biến dạng tấm lưới
Kéo thanh biến đổi hoặc chọn mẫu ma trận để xem lưới bị kéo giãn; vector thử quay quanh sẽ thẳng hàng với các hướng riêng.
:::

:::theorem Phép biến đổi tuyến tính, Trị riêng và Vector riêng
Cho ma trận vuông $A$ kích thước $n \times n$ tác động lên không gian vector $\mathbb{R}^n$ (hoặc $\mathbb{C}^n$). Một vector khác không $\mathbf{v} \neq \mathbf{0}$ được gọi là **vector riêng (eigenvector)** ứng với **trị riêng (eigenvalue)** $\lambda$ nếu:

$$A\mathbf{v} = \lambda \mathbf{v}$$

Để tìm các trị riêng $\lambda$, ta viết lại phương trình thành $(A - \lambda I)\mathbf{v} = \mathbf{0}$, với $I$ là ma trận đơn vị. Vì $\mathbf{v} \neq \mathbf{0}$, ma trận $(A - \lambda I)$ không thể khả nghịch, do đó định thức (determinant) của nó phải bằng $0$:

$$\det(A - \lambda I) = 0$$

Đây là **phương trình đặc trưng (characteristic equation)** của ma trận $A$. Khi một ma trận có $n$ vector riêng độc lập tuyến tính xếp thành các cột của ma trận $P$ và các trị riêng tương ứng nằm trên đường chéo của ma trận $D$, ta có công thức chéo hóa (diagonalization) nổi tiếng:

$$A = P D P^{-1} \quad \implies \quad A^k = P D^k P^{-1}$$
:::

:::example Tìm trị riêng và vector riêng của ma trận $2 \times 2$
Xét phép biến đổi tuyến tính trên mặt phẳng cho bởi ma trận:

$$A = \begin{pmatrix} 4 & 1 \\ 2 & 3 \end{pmatrix}$$

Hãy tìm các hướng bất biến (vector riêng) và hệ số co giãn (trị riêng) của nó.

**Bước 1: Lập phương trình đặc trưng.**

Ta tính định thức $\det(A - \lambda I) = 0$:

$$\det \begin{pmatrix} 4 - \lambda & 1 \\ 2 & 3 - \lambda \end{pmatrix} = (4 - \lambda)(3 - \lambda) - (1 \cdot 2) = 0$$

Khai triển biểu thức:

$$\lambda^2 - 7\lambda + 12 - 2 = \lambda^2 - 7\lambda + 10 = 0$$

Phân tích thành nhân tử: $(\lambda - 5)(\lambda - 2) = 0$. Vậy ma trận $A$ có hai trị riêng là $\lambda_1 = 5$ và $\lambda_2 = 2$.

**Bước 2: Tìm vector riêng ứng với $\lambda_1 = 5$.**

Thay $\lambda_1 = 5$ vào $(A - 5I)\mathbf{v} = \mathbf{0}$:

$$\begin{pmatrix} -1 & 1 \\ 2 & -2 \end{pmatrix} \begin{pmatrix} x \\ y \end{pmatrix} = \begin{pmatrix} 0 \\ 0 \end{pmatrix} \implies -x + y = 0 \implies y = x$$

Chọn $x = 1$, ta thu được vector riêng $\mathbf{v}_1 = \begin{pmatrix} 1 \\ 1 \end{pmatrix}$. Kiểm tra nhanh: $A\mathbf{v}_1 = \begin{pmatrix} 4 \cdot 1 + 1 \cdot 1 \\ 2 \cdot 1 + 3 \cdot 1 \end{pmatrix} = \begin{pmatrix} 5 \\ 5 \end{pmatrix} = 5\mathbf{v}_1$. Đúng hướng, dài gấp 5 lần!

**Bước 3: Tìm vector riêng ứng với $\lambda_2 = 2$.**

Thay $\lambda_2 = 2$ vào $(A - 2I)\mathbf{v} = \mathbf{0}$:

$$\begin{pmatrix} 2 & 1 \\ 2 & 1 \end{pmatrix} \begin{pmatrix} x \\ y \end{pmatrix} = \begin{pmatrix} 0 \\ 0 \end{pmatrix} \implies 2x + y = 0 \implies y = -2x$$

Chọn $x = 1$, ta được vector riêng $\mathbf{v}_2 = \begin{pmatrix} 1 \\ -2 \end{pmatrix}$. Thử lại: $A\mathbf{v}_2 = \begin{pmatrix} 4 - 2 \\ 2 - 6 \end{pmatrix} = \begin{pmatrix} 2 \\ -4 \end{pmatrix} = 2\mathbf{v}_2$. Trục này không đổi hướng và chỉ giãn dài gấp đôi!
:::

:::diagram ex-eigen-directions | Ma trận A có hai hướng bất biến: v₁ = (1, 1) giãn 5 lần, v₂ = (1, −2) giãn 2 lần.
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Ngày nay, đại số tuyến tính là "nhiên liệu" vận hành gần như toàn bộ thế giới số xung quanh chúng ta:

- **Trí tuệ nhân tạo & Học sâu (Deep Learning):** Mỗi lớp của mạng nơ-ron (Neural Network) hay mô hình ngôn ngữ lớn (LLM) đều là chuỗi phép nhân ma trận khổng lồ trên GPU, còn kỹ thuật giảm chiều dữ liệu PCA (Principal Component Analysis) trực tiếp trích xuất các vector riêng có phương sai lớn nhất để nén dữ liệu mà ít mất thông tin nhất.
- **Công cụ tìm kiếm Google PageRank:** Hàng tỷ trang web tạo thành một ma trận chuyển tiếp Markov khổng lồ. Thứ hạng uy tín của mỗi trang chính là các thành phần của vector riêng ứng với trị riêng $\lambda = 1$.
- **Đồ họa 3D & Cơ học lượng tử:** Mọi thao tác xoay nhân vật, chiếu phối cảnh camera trong game đều dùng ma trận $4 \times 4$; trong khi ở thế giới hạ nguyên tử, mức năng lượng của nguyên tử lại chính là các trị riêng của toán tử năng lượng Schrödinger.

Để mở rộng góc nhìn, bạn có thể khám phá cách giải tích và số phức giao thoa cùng đại số qua các bài viết sau:
- [Số phức & Canh bạc của Cardano](/math/thpt/complex-numbers-and-cardano) — nơi những trị riêng phức xuất hiện khi ma trận thực hiện phép xoay thuần túy trên mặt phẳng.
- [Phép tính Vi tích phân Newton–Leibniz](/math/thpt/calculus-newton-leibniz) — cầu nối khi không gian vector mở rộng thành không gian hàm vô hạn chiều.
- [Lý thuyết Đồ thị & Bảy cây cầu Königsberg](/math/university/graph-theory-euler-konigsberg) — khám phá mối liên hệ sâu sắc giữa ma trận kề và cấu trúc mạng lưới trong [Đồ thị (Graph)](/algo/graph-theory/graph).

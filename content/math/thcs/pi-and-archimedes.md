---
title: "Số Pi (π) & Cuộc rượt đuổi vòng tròn của Archimedes"
subtitle: "Làm thế nào Archimedes kẹp chặt đường tròn giữa đa giác 96 cạnh để tìm ra hằng số kỳ diệu nhất vũ trụ"
description: "Hành trình đi tìm giá trị số Pi từ thời Babylon, phương pháp vắt kiệt bằng đa giác 96 cạnh của Archimedes đến kỷ lục của Tổ Xung Chi."
level: "thcs"
era: "~250 TCN – V SCN"
mathematician: "Archimedes & Tổ Xung Chi"
categoryId: "math-thcs-geometry"
difficulty: 2
sortOrder: 3
tags:
  - "hình học"
  - "số pi"
  - "archimedes"
  - "đường tròn"
  - "thcs"
---

:::story Cuộc rượt đuổi đường cong không hồi kết
Từ thuở con người phát minh ra bánh xe, một câu hỏi vừa đơn giản vừa hóc búa đã xuất hiện: *nếu lấy một sợi dây quấn vừa khít một vòng quanh miệng giếng tròn, sợi dây đó dài gấp mấy lần đường kính của giếng?*

Người Babylon cổ đại ước lượng con số ấy bằng $3{,}125$. Người Ai Cập trên cuộn giấy cói *Rhind Papyrus* (khoảng năm 1650 TCN) viết một quy tắc tính diện tích tương đương giá trị khoảng $3{,}1605$. Nhưng mọi phép đo bằng dây thừng và cát bụi đều vấp phải giới hạn của mắt thường: đường tròn luôn cong trơn mượt, trong khi thước đo lại thẳng tắp. Làm sao lấy thước thẳng mà đo trọn vẹn một đường cong?

Khoảng năm 250 trước Công nguyên, tại thành phố cảng Syracuse trên đảo Sicily, thiên tài **Archimedes** đã nảy ra một ý tưởng táo bạo bậc nhất lịch sử toán học. Thay vì cố đo trực tiếp đường tròn trơn trượt, ông biến nó thành cuộc vây bắt hai gọng kìm. Ông vẽ một hình lục giác đều nằm lọt thỏm **bên trong** đường tròn (đa giác nội tiếp) và một hình lục giác đều khác ôm chặt **bên ngoài** đường tròn (đa giác ngoại tiếp). Chu vi đường tròn chắc chắn phải bị kẹp ở giữa chu vi hai hình lục giác này! Chưa hài lòng, ông nhân đôi số cạnh hết lần này đến lần khác: từ $6$ cạnh lên $12$, rồi $24$, $48$, và cuối cùng dừng lại ở **đa giác đều $96$ cạnh** — tất cả được tính toán hoàn toàn bằng tay trên cát và giấy cói, khi hệ số thập phân còn chưa hề ra đời.
:::

:::mathematician Archimedes xứ Syracuse | ~287 – ~212 TCN • Hy Lạp cổ đại (Sicily)
Được mệnh danh là nhà toán học, vật lý học và kỹ sư vĩ đại nhất thời cổ đại, Archimedes đã đặt nền móng cho thủy tĩnh học, nguyên lý đòn bẩy và tư duy vi tích phân sớm hơn Newton gần hai thiên niên kỷ. Không chỉ tìm ra giới hạn cực chuẩn cho $\pi$ và công thức thể tích hình cầu, ông còn thiết kế nhiều cỗ máy phòng thủ bảo vệ thành Syracuse trước hạm đội La Mã. Tương truyền khi thành bị hạ năm 212 TCN, câu nói cuối cùng của ông với người lính La Mã đang bước vào là: *"Đừng làm hỏng các vòng tròn của ta!"*
:::

:::timeline Dòng thời gian lịch sử
- **~1900 – 1650 TCN** — Người Babylon dùng xấp xỉ $25/8 = 3{,}125$; người Ai Cập trong cuộn giấy *Rhind* dùng $(16/9)^2 \approx 3{,}1605$.
- **~250 TCN** — Archimedes công bố tác phẩm *Về phép đo đường tròn*, dùng đa giác $96$ cạnh chứng minh chặt chẽ $3\frac{10}{71} < \pi < 3\frac{1}{7}$ (tức $3{,}1408 < \pi < 3{,}1429$).
- **~263 SCN** — Nhà toán học Trung Hoa **Lưu Huy** dùng đa giác $3072$ cạnh tìm ra $\pi \approx 3{,}14159$.
- **~480 SCN** — **Tổ Xung Chi** cùng con trai đẩy phương pháp đa giác lên tới $24576$ cạnh, tìm ra phân số huyền thoại $\frac{355}{113} \approx 3{,}1415929$, giữ kỷ lục chính xác nhất thế giới suốt gần $1000$ năm.
- **1706 & 1761** — William Jones lần đầu dùng ký hiệu chữ Hy Lạp $\pi$ (viết tắt của *perimetros* — chu vi); Johann Lambert chứng minh $\pi$ là số vô tỷ (irrational number).
:::

## Hiểu bản chất thật đơn giản

Tại sao dù là bánh xe đạp nhỏ xíu hay quỹ đạo khổng lồ quanh Mặt Trời, tỷ số giữa chu vi và đường kính của mọi hình tròn lại **luôn bằng đúng một hằng số $\pi$ duy nhất**? Câu trả lời nằm ở tính chất đồng dạng: mọi đường tròn đều có hình dáng giống hệt nhau! Khi bạn phóng to đường kính lên gấp đôi, chu vi cũng tự động giãn ra gấp đôi. Do đó, thương số $C / d$ không bao giờ phụ thuộc vào kích thước to nhỏ.

Còn công thức diện tích hình tròn $S = \pi r^2$ đến từ đâu? Hãy tưởng tượng một chiếc bánh pizza tròn bán kính $r$ và chu vi $C = 2\pi r$. Bạn cắt chiếc bánh thành $16$, rồi $64$, rồi hàng nghìn lát hình quạt thật mảnh và xếp chúng xen kẽ ngược đầu nhau: một lát hướng mũi nhọn lên, lát kế tiếp hướng mũi nhọn xuống.

Càng chia lát bánh mỏng bao nhiêu, hình ghép thu được càng giống một **hình chữ nhật** bấy nhiêu:
- Chiều rộng của hình chữ nhật chính bằng độ dài cạnh lát cắt, tức bằng bán kính $r$.
- Chiều dài của hình chữ nhật gồm một nửa số vỏ bánh ở mép trên và một nửa ở mép dưới, nên bằng đúng một nửa chu vi: $\frac{C}{2} = \frac{2\pi r}{2} = \pi r$.

Nhân chiều dài với chiều rộng, ta thu được diện tích hình tròn một cách trực quan tuyệt đẹp: $S = (\pi r) \times r = \pi r^2$.

:::visual archimedes-polygons | Kẹp số π giữa hai đa giác
Chọn số cạnh $n$ (6, 12, 24, 48, 96) để xem đa giác nội tiếp và ngoại tiếp ép chặt dần giá trị của $\pi$.
:::

:::theorem Chu vi, Diện tích hình tròn & Bất đẳng thức Archimedes
Với mọi đường tròn có bán kính (radius) $r$ và đường kính (diameter) $d = 2r$, tỷ số giữa chu vi (circumference) $C$ và đường kính $d$ là hằng số $\pi \approx 3{,}14159265\dots$:

$$C = \pi d = 2\pi r, \qquad S = \pi r^2$$

**Bất đẳng thức kẹp của Archimedes (đa giác 96 cạnh):**
Bằng cách tính chu vi đa giác đều $96$ cạnh nội tiếp và ngoại tiếp, Archimedes đã chứng minh chặt chẽ rằng:

$$3\frac{10}{71} < \pi < 3\frac{1}{7} \qquad \left(\text{tức } 3{,}140845\dots < \pi < 3{,}142857\dots\right)$$

**Ý tưởng chia đôi góc của Archimedes:** Nếu đa giác đều $n$ cạnh nội tiếp đường tròn bán kính $1$ có độ dài mỗi cạnh là $s_n$, thì khi nhân đôi lên $2n$ cạnh, độ dài cạnh mới $s_{2n}$ được tính bằng Định lý Pythagoras:

$$s_{2n} = \sqrt{2 - \sqrt{4 - s_n^2}}$$
:::

:::example Ví dụ từng bước: So sánh phần vỏ viền và diện tích bánh Pizza
Một tiệm bánh bán hai cỡ pizza hình tròn có độ dày giống hệt nhau:
- **Cỡ vừa:** đường kính $d_1 = 20\text{ cm}$ (bán kính $r_1 = 10\text{ cm}$).
- **Cỡ lớn:** đường kính $d_2 = 30\text{ cm}$ (bán kính $r_2 = 15\text{ cm}$).

1. Tính chu vi viền bánh (độ dài vỏ) và diện tích bề mặt của mỗi chiếc bánh (lấy $\pi \approx 3{,}14$).
2. Nếu bánh cỡ vừa giá $100\,000\text{ đ}$ và bánh cỡ lớn giá $200\,000\text{ đ}$, mua bánh nào lợi hơn về mặt lượng bánh?

**Lời giải:**

**Bước 1: Tính chu vi và diện tích bánh cỡ vừa ($r_1 = 10\text{ cm}$).**
$$\begin{aligned}
C_1 &= 2\pi r_1 \approx 2 \times 3{,}14 \times 10 = 62{,}8\text{ cm} \\
S_1 &= \pi r_1^2 \approx 3{,}14 \times 10^2 = 314\text{ cm}^2
\end{aligned}$$

**Bước 2: Tính chu vi và diện tích bánh cỡ lớn ($r_2 = 15\text{ cm}$).**
$$\begin{aligned}
C_2 &= 2\pi r_2 \approx 2 \times 3{,}14 \times 15 = 94{,}2\text{ cm} \\
S_2 &= \pi r_2^2 \approx 3{,}14 \times 15^2 = 3{,}14 \times 225 = 706{,}5\text{ cm}^2
\end{aligned}$$

**Bước 3: So sánh hiệu quả chi phí.**
Đường kính bánh cỡ lớn chỉ gấp $1{,}5$ lần bánh cỡ vừa ($30 / 20 = 1{,}5$), nhưng vì diện tích tỷ lệ với **bình phương** bán kính nên lượng bánh tăng lên gấp:

$$\frac{S_2}{S_1} = \left(\frac{15}{10}\right)^2 = 1{,}5^2 = 2{,}25\text{ lần!}$$

Trong khi giá tiền chỉ gấp $2$ lần ($200\,000 / 100\,000 = 2$), lượng bánh lại nhiều hơn tới $2{,}25$ lần ($706{,}5\text{ cm}^2$ so với $2 \times 314 = 628\text{ cm}^2$). Vậy mua một chiếc bánh cỡ lớn lợi hơn hẳn so với mua hai chiếc cỡ vừa!
:::

:::diagram ex-pi-pizza | Pizza cỡ vừa (r = 10 cm) và cỡ lớn (r = 15 cm): diện tích 314 cm² và 706,5 cm².
:::

## Ứng dụng ngày nay & Liên kết mở rộng

Ngày nay, $\pi$ xuất hiện ở những nơi tưởng chừng chẳng liên quan gì đến hình tròn: từ chu kỳ dao động của con lắc đồng hồ, quy luật phân bố xác suất hình chuông (phân phối chuẩn), sóng âm thanh, tín hiệu Wi-Fi cho tới phương trình trường hấp dẫn của Einstein. Trong kỹ thuật vũ trụ, NASA chỉ cần dùng khoảng $15$ chữ số thập phân của $\pi$ là đủ để tính chu vi quỹ đạo tàu Voyager ở rìa Hệ Mặt Trời với sai số nhỏ hơn đường kính một nguyên tử hydro! Tuy nhiên, các siêu máy tính hiện đại vẫn liên tục tính $\pi$ đến hơn $100$ nghìn tỷ chữ số thập phân như một bài kiểm tra sức mạnh phần cứng và thuật toán tối ưu.

Để hiểu sâu hơn những công cụ đứng sau phương pháp của Archimedes:
- [Định lý Pythagoras](/math/thcs/pythagorean-theorem) — chìa khóa giúp Archimedes tính độ dài cạnh đa giác khi nhân đôi từ $6 \to 12 \to 24 \to 48 \to 96$ cạnh.
- [Định lý Thales & Tam giác đồng dạng](/math/thcs/thales-and-similar-triangles) — lý do hình học chứng minh tỷ số $C/d$ là hằng số bất biến cho mọi đường tròn.
- [Lượng giác & Thiên văn học cổ đại](/math/thpt/trigonometry-and-astronomy) — nơi góc đo được chuyển sang đơn vị radian gắn liền với $\pi$.

package com.dayi.app

import kotlin.random.Random

data class Quote(val text: String, val who: String)

object Quotes {
    private val all = listOf(
        Quote("Tuổi trẻ chẳng trở lại, một ngày khó có hai buổi sáng. Hãy gắng sức cho đúng lúc, năm tháng chẳng đợi ai.", "Đào Tiềm"),
        Quote("Gỗ mục không thể chạm trổ, tường đất bẩn không thể trát.", "Khổng Tử, nói về học trò Tể Dư ngủ ngày"),
        Quote("Cái đã qua cứ trôi như dòng nước này, ngày đêm không ngừng nghỉ.", "Khổng Tử"),
        Quote("Không phải ta có quá ít thời gian, mà là ta bỏ phí quá nhiều.", "Seneca"),
        Quote("Trong lúc ta chần chừ, đời người cứ thế trôi qua.", "Seneca"),
        Quote("Sáng nào khó dậy, hãy tự nhủ: ta dậy để làm việc của một con người. Hay ta sinh ra là để nằm trong chăn cho ấm?", "Marcus Aurelius"),
        Quote("Chuyến đi ngàn dặm bắt đầu từ một bước chân.", "Lão Tử"),
        Quote("Không chắt chiu từng bước nhỏ thì không thể đến nơi ngàn dặm.", "Tuân Tử"),
        Quote("Nghiệp giỏi nhờ siêng năng, bỏ phế vì ham chơi.", "Hàn Dũ"),
        Quote("Thiếu niên dễ già, học khó thành. Một tấc bóng quang âm cũng không được xem nhẹ.", "tương truyền của Chu Hy"),
        Quote("Các hành là vô thường, hãy tinh tấn, chớ buông lung.", "Đức Phật"),
        Quote("Thắng được người là có sức, thắng được chính mình mới là mạnh.", "Lão Tử")
    )

    fun random(except: Quote? = null): Quote {
        var q = all[Random.nextInt(all.size)]
        while (q == except && all.size > 1) q = all[Random.nextInt(all.size)]
        return q
    }
}

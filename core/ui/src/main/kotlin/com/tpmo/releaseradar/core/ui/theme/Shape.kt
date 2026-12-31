package com.tpmo.releaseradar.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

internal val ReleaseRadarShapes =
    Shapes(
        // 风险标签、版本标签
        extraSmall = RoundedCornerShape(4.dp),
        // 仓库头像、小型按钮
        small = RoundedCornerShape(8.dp),
        // Release 卡片、搜索框、备注输入框
        medium = RoundedCornerShape(12.dp),
        // 大型卡片、内容容器
        large = RoundedCornerShape(16.dp),
        // 弹窗、底部抽屉
        extraLarge = RoundedCornerShape(24.dp),
    )

package com.example.data

import com.example.data.model.GuideCandle
import com.example.data.model.PatternGuideItem

object PatternCatalog {
    val patterns: List<PatternGuideItem> = listOf(
        PatternGuideItem(
            id = "bullish_engulfing",
            name = "Bullish Engulfing",
            category = "Bullish Reversal",
            expectedDirection = "UP",
            shortSignal = "Strong buyer takeover after a downtrend",
            hinglishExplanation = "Jab ek chhoti red candle ke baad ek badi green candle banti hai jo pichhli red candle ki poori body ko cover (engulf) kar leti hai, iska matlab buyers ne sellers ko hara diya hai. Next 5 minutes me UP move aane ka high chance hota hai.",
            englishExplanation = "A large green candle completely engulfs the prior smaller red candle after a pullback. This signals aggressive buyer demand absorbing selling pressure, often sparking an upward 5-minute impulse.",
            keyConfirmationTip = "Best at key support with rising volume and next candle holding above the green candle's midpoint.",
            candles = listOf(
                GuideCandle(0.75f, 0.80f, 0.58f, 0.62f),
                GuideCandle(0.62f, 0.66f, 0.45f, 0.48f),
                GuideCandle(0.48f, 0.52f, 0.34f, 0.38f),
                GuideCandle(0.35f, 0.72f, 0.32f, 0.68f),
                GuideCandle(0.68f, 0.85f, 0.64f, 0.82f),
            )
        ),
        PatternGuideItem(
            id = "bearish_engulfing",
            name = "Bearish Engulfing",
            category = "Bearish Reversal",
            expectedDirection = "DOWN",
            shortSignal = "Sellers overpower buyers at resistance",
            hinglishExplanation = "Uptrend ya resistance ke paas ek chhoti green candle ke baad ek badi red candle banti hai jo green candle ko poori tarah dhhak leti hai. Iska matlab sellers control le chuke hain aur next 5 minutes me market DOWN ja sakta hai.",
            englishExplanation = "At resistance or after an upswing, a large red candle completely engulfs the previous green candle. Sellers decisively take control, favoring a short-term downward move.",
            keyConfirmationTip = "Strongest when formed at a recent swing high or rejection wick zone.",
            candles = listOf(
                GuideCandle(0.28f, 0.44f, 0.25f, 0.40f),
                GuideCandle(0.40f, 0.58f, 0.37f, 0.54f),
                GuideCandle(0.54f, 0.68f, 0.50f, 0.63f),
                GuideCandle(0.66f, 0.70f, 0.30f, 0.34f),
                GuideCandle(0.34f, 0.38f, 0.16f, 0.20f),
            )
        ),
        PatternGuideItem(
            id = "hammer",
            name = "Hammer Candlestick",
            category = "Bullish Reversal",
            expectedDirection = "UP",
            shortSignal = "Long lower wick rejects lower prices",
            hinglishExplanation = "Downtrend ke bottom par chhoti body aur niche lambi wick (2x se zyada) wali candle banti hai. Niche sellers price ko le gaye par buyers ne wapas upar kheench liya. Yeh next 5 minutes me UP bounce dikhata hai.",
            englishExplanation = "Appearing after a decline, a small upper body with a long lower wick shows sellers pushed price down intraday before buyers aggressively rejected the lows.",
            keyConfirmationTip = "Wait for the next 5m candle to break above the Hammer's high for safer confirmation.",
            candles = listOf(
                GuideCandle(0.82f, 0.85f, 0.62f, 0.65f),
                GuideCandle(0.65f, 0.68f, 0.46f, 0.50f),
                GuideCandle(0.50f, 0.54f, 0.36f, 0.39f),
                GuideCandle(0.42f, 0.48f, 0.16f, 0.46f),
                GuideCandle(0.47f, 0.70f, 0.45f, 0.66f),
            )
        ),
        PatternGuideItem(
            id = "shooting_star",
            name = "Shooting Star",
            category = "Bearish Reversal",
            expectedDirection = "DOWN",
            shortSignal = "Long upper wick shows heavy selling",
            hinglishExplanation = "Upar ke level par chhoti body aur upar lambi wick banti hai. Buyers ne price upar le jaane ki koshish ki par sellers ne turant pressure dal ke niche close kar diya. Next 5 minutes me DOWN movement expected hota hai.",
            englishExplanation = "Formed after an upward push, its long upper shadow indicates buyers failed to hold higher prices and sellers forced the close near the low.",
            keyConfirmationTip = "Confirmation happens when the following candle breaks below the Shooting Star's low.",
            candles = listOf(
                GuideCandle(0.22f, 0.40f, 0.20f, 0.36f),
                GuideCandle(0.36f, 0.54f, 0.34f, 0.50f),
                GuideCandle(0.50f, 0.64f, 0.48f, 0.60f),
                GuideCandle(0.60f, 0.88f, 0.55f, 0.58f),
                GuideCandle(0.57f, 0.60f, 0.34f, 0.38f),
            )
        ),
        PatternGuideItem(
            id = "bull_flag",
            name = "Bullish Flag Breakout",
            category = "Bullish Continuation",
            expectedDirection = "UP",
            shortSignal = "Tight pause after rally followed by breakout",
            hinglishExplanation = "Ek tez UP rally (pole) ke baad market thoda sideways ya halki ghirawat me rukta hai (flag), aur phir upar ki trendline tod ke green candle close deta hai. Yeh continuation pattern hai — next 5 min UP momentum continue rehta hai.",
            englishExplanation = "After a strong upward impulse (the pole), price consolidates tightly in a mild downward channel (the flag) before breaking upward with renewed momentum.",
            keyConfirmationTip = "Look for a decisive breakout candle closing above the upper flag trendline.",
            candles = listOf(
                GuideCandle(0.20f, 0.45f, 0.18f, 0.42f),
                GuideCandle(0.42f, 0.72f, 0.40f, 0.68f),
                GuideCandle(0.68f, 0.71f, 0.56f, 0.59f),
                GuideCandle(0.59f, 0.63f, 0.50f, 0.54f),
                GuideCandle(0.55f, 0.86f, 0.54f, 0.83f),
            )
        ),
        PatternGuideItem(
            id = "double_top",
            name = "Double Top (M Pattern)",
            category = "Bearish Reversal",
            expectedDirection = "DOWN",
            shortSignal = "Price fails twice at resistance & breaks neckline",
            hinglishExplanation = "Market ek hi resistance level par do baar jaakar wapas girta hai ('M' shape) aur beech ka support (neckline) tod deta hai. Iska matlab buyers resistance paar nahi kar pa rahe — next 5 min me DOWN move aata hai.",
            englishExplanation = "Price tests the same resistance peak twice without breaking higher, forming an 'M' shape. Breaking below the middle neckline triggers bearish continuation.",
            keyConfirmationTip = "Watch the neckline breakdown candle; avoid entering before the neckline breaks.",
            candles = listOf(
                GuideCandle(0.35f, 0.78f, 0.33f, 0.75f),
                GuideCandle(0.75f, 0.77f, 0.48f, 0.52f),
                GuideCandle(0.52f, 0.79f, 0.50f, 0.76f),
                GuideCandle(0.76f, 0.78f, 0.45f, 0.48f),
                GuideCandle(0.48f, 0.50f, 0.22f, 0.25f),
            )
        ),
        PatternGuideItem(
            id = "double_bottom",
            name = "Double Bottom (W Pattern)",
            category = "Bullish Reversal",
            expectedDirection = "UP",
            shortSignal = "Strong support holds twice, breaks neckline UP",
            hinglishExplanation = "Price ek hi support par do baar ruk kar bounce karta hai ('W' shape) aur beech ka resistance (neckline) upar tod deta hai. Yeh dikhata hai ki niche strong demand hai aur next 5 min market UP ja sakta hai.",
            englishExplanation = "Price bounces twice off the same horizontal support, creating a 'W' formation. A candle closing above the central neckline confirms bullish momentum.",
            keyConfirmationTip = "Strongest when the second bottom has slightly higher lows or a bullish reversal candle.",
            candles = listOf(
                GuideCandle(0.75f, 0.78f, 0.26f, 0.30f),
                GuideCandle(0.30f, 0.56f, 0.28f, 0.52f),
                GuideCandle(0.52f, 0.55f, 0.27f, 0.31f),
                GuideCandle(0.31f, 0.62f, 0.29f, 0.58f),
                GuideCandle(0.58f, 0.85f, 0.56f, 0.82f),
            )
        ),
        PatternGuideItem(
            id = "bear_flag",
            name = "Bearish Flag Breakdown",
            category = "Bearish Continuation",
            expectedDirection = "DOWN",
            shortSignal = "Brief weak bounce after drop, then breakdown",
            hinglishExplanation = "Tez girawat ke baad market thoda upar ya sideways pause leta hai par buyers me dum nahi dikhta. Jaise hi niche ki support line toot-ti hai, next 5 minutes me DOWN trend fir se shuru ho jata hai.",
            englishExplanation = "Following a sharp sell-off, price drifts weakly upward inside a narrow channel before breaking below support to resume the downtrend.",
            keyConfirmationTip = "Enter/study after a solid red candle closes below the lower channel support.",
            candles = listOf(
                GuideCandle(0.84f, 0.86f, 0.54f, 0.58f),
                GuideCandle(0.58f, 0.60f, 0.30f, 0.34f),
                GuideCandle(0.34f, 0.45f, 0.32f, 0.42f),
                GuideCandle(0.42f, 0.50f, 0.38f, 0.46f),
                GuideCandle(0.45f, 0.47f, 0.16f, 0.19f),
            )
        )
    )
}

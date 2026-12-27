package com.rayanak.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101B2D)
private val Panel = Color(0xFF1B2A40)
private val Teal = Color(0xFF12B8A6)
private val Muted = Color(0xFF9FB0C5)
private val Paper = Color(0xFFF4F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("rayanak", MODE_PRIVATE)
        setContent {
            var points by remember { mutableIntStateOf(prefs.getInt("points", 0)) }
            var completed by remember { mutableIntStateOf(prefs.getInt("completed", 0)) }
            fun addPoints(value: Int) {
                points += value
                completed += 1
                prefs.edit().putInt("points", points).putInt("completed", completed).apply()
            }
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Teal, background = Navy, surface = Panel,
                onPrimary = Navy, onBackground = Color.White, onSurface = Color.White
            )) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    RayanakApp(points, completed, ::addPoints)
                }
            }
        }
    }
}

data class Lesson(val title: String, val subtitle: String, val duration: String, val body: String)

private val lessons = listOf(
    Lesson("آشنایی با کامپیوتر", "کامپیوتر چیست و چه کاربردی دارد؟", "۵ دقیقه",
        "کامپیوتر دستگاهی الکترونیکی است که داده‌ها را دریافت، پردازش و ذخیره می‌کند و نتیجه را نمایش می‌دهد. از کامپیوتر برای آموزش، ارتباط، طراحی، محاسبات و سرگرمی استفاده می‌شود."),
    Lesson("سخت‌افزار و نرم‌افزار", "اجزای فیزیکی و برنامه‌های کامپیوتر", "۷ دقیقه",
        "سخت‌افزار بخش‌های قابل لمس مانند نمایشگر، صفحه‌کلید و پردازنده است. نرم‌افزار مجموعه دستورهایی است که به کامپیوتر می‌گوید چه کاری انجام دهد؛ مانند سیستم‌عامل و مرورگر."),
    Lesson("آشنایی با ویندوز", "سیستم‌عامل و مدیریت فایل‌ها", "۸ دقیقه",
        "سیستم‌عامل منابع کامپیوتر را مدیریت می‌کند و راه ارتباط کاربر با دستگاه است. در ویندوز می‌توان فایل‌ها و پوشه‌ها را ساخت، جابه‌جا کرد، تغییر نام داد و حذف کرد."),
    Lesson("اینترنت و مرورگر", "وب‌سایت‌ها و جست‌وجوی امن", "۶ دقیقه",
        "اینترنت شبکه‌ای جهانی از دستگاه‌های متصل به هم است. مرورگر برنامه‌ای مانند Chrome یا Firefox است که برای باز کردن وب‌سایت‌ها استفاده می‌شود. هنگام استفاده از اینترنت، از رمزهای قوی استفاده کنید و روی پیوندهای ناشناس کلیک نکنید.")
)

data class Question(val text: String, val options: List<String>, val answer: Int, val explanation: String)
private val questions = listOf(
    Question("کدام گزینه یک وسیله سخت‌افزاری است؟", listOf("سیستم‌عامل", "صفحه‌کلید", "مرورگر", "برنامه نقاشی"), 1, "صفحه‌کلید یک قطعه فیزیکی و قابل لمس است؛ پس سخت‌افزار محسوب می‌شود."),
    Question("وظیفه اصلی سیستم‌عامل چیست؟", listOf("مدیریت منابع کامپیوتر", "چاپ کاغذ", "افزایش اندازه نمایشگر", "ساخت برق"), 0, "سیستم‌عامل منابع سخت‌افزاری و اجرای برنامه‌ها را مدیریت می‌کند."),
    Question("کدام برنامه برای مشاهده وب‌سایت‌ها استفاده می‌شود؟", listOf("ماشین‌حساب", "مرورگر", "فایل فشرده‌ساز", "ویرایشگر تصویر"), 1, "مرورگر وب برای باز کردن و نمایش صفحات اینترنتی به کار می‌رود."),
    Question("کدام مورد نمونه‌ای از نرم‌افزار است؟", listOf("ماوس", "نمایشگر", "پردازشگر", "برنامه واژه‌پرداز"), 3, "برنامه واژه‌پرداز مجموعه‌ای از دستورهاست و یک نرم‌افزار محسوب می‌شود.")
)

@Composable
fun RayanakApp(points: Int, completed: Int, onEarn: (Int) -> Unit) {
    var page by remember { mutableStateOf("خانه") }
    var selectedLesson by remember { mutableStateOf<Lesson?>(null) }
    Scaffold(
        containerColor = Navy,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                val items = listOf("خانه", "درس‌ها", "آزمون", "پروفایل")
                val icons = listOf(Icons.Default.Home, Icons.Default.MenuBook, Icons.Default.Quiz, Icons.Default.Person)
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = page == item,
                        onClick = { page = item; selectedLesson = null },
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Teal, selectedTextColor = Teal,
                            indicatorColor = Teal.copy(alpha = 0.15f),
                            unselectedIconColor = Muted, unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (selectedLesson != null) {
                LessonDetail(selectedLesson!!) { selectedLesson = null }
            } else when (page) {
                "خانه" -> HomeScreen(points, completed, onLessons = { page = "درس‌ها" }, onQuiz = { page = "آزمون" })
                "درس‌ها" -> LessonsScreen { selectedLesson = it }
                "آزمون" -> QuizScreen(onEarn)
                else -> ProfileScreen(points, completed)
            }
        }
    }
}

@Composable
fun Header(title: String, subtitle: String? = null) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color.White)
        if (subtitle != null) {
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
fun HomeScreen(points: Int, completed: Int, onLessons: () -> Unit, onQuiz: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            Header("سلام، به رایانک خوش آمدی 👋", "یادگیری کامپیوتر را از همین‌جا شروع کن")
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("مسیر یادگیری تو", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(levelName(points), fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Teal)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$points امتیاز", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("$completed پاسخ ثبت‌شده", color = Muted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (points % 100) / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = Teal, trackColor = Navy, strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    Text("تا سطح بعدی: ${100 - (points % 100)} امتیاز", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 7.dp))
                }
            }
        }
        item {
            Text("ادامه یادگیری", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 12.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionCard("📚", "مشاهده درس‌ها", "مطالب آموزشی", onLessons, Modifier.weight(1f))
                ActionCard("🧠", "شرکت در آزمون", "سنجش دانسته‌ها", onQuiz, Modifier.weight(1f))
            }
        }
        item {
            Text("دوره‌های پیشنهادی", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 12.dp))
            lessons.take(3).forEachIndexed { i, lesson ->
                LessonRow(lesson, i + 1) { onLessons() }
            }
        }
    }
}

@Composable
fun ActionCard(emoji: String, title: String, subtitle: String, action: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier.clickable { action() }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 27.sp)
            Spacer(Modifier.height(10.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
fun LessonsScreen(onOpen: (Lesson) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 20.dp)) {
        item { Header("درس‌های آموزشی", "قدم‌به‌قدم مهارت‌های کامپیوتری را یاد بگیر") }
        items(lessons.size) { index -> LessonRow(lessons[index], index + 1) { onOpen(lessons[index]) } }
    }
}

@Composable
fun LessonRow(lesson: Lesson, number: Int, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(Teal.copy(alpha = 0.15f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text(number.toString().padStart(2, '0'), color = Teal, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(lesson.title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(lesson.subtitle, color = Muted, fontSize = 11.sp)
                Text(lesson.duration, color = Teal, fontSize = 10.sp)
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Muted)
        }
    }
}

@Composable
fun LessonDetail(lesson: Lesson, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("‹  بازگشت به درس‌ها", color = Teal, modifier = Modifier.clickable { onBack() }.padding(vertical = 8.dp))
        Spacer(Modifier.height(20.dp))
        Text(lesson.title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(lesson.subtitle, color = Muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Text(lesson.body, color = Color.White, fontSize = 17.sp, lineHeight = 30.sp, textAlign = TextAlign.Start, modifier = Modifier.padding(20.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text("پس از مطالعه، دانسته‌هایت را در بخش آزمون بسنج.", color = Teal, fontSize = 13.sp)
    }
}

@Composable
fun QuizScreen(onEarn: (Int) -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var answered by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    if (finished) {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("🏆", fontSize = 58.sp)
            Text("آزمون به پایان رسید", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("امتیاز این آزمون: $score از ${questions.size * 10}", color = Teal, fontSize = 18.sp, modifier = Modifier.padding(12.dp))
            Button(onClick = { index = 0; selected = -1; answered = false; score = 0; finished = false }, colors = ButtonDefaults.buttonColors(containerColor = Teal)) { Text("آزمون دوباره") }
        }
    } else {
        val q = questions[index]
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Header("آزمون دانسته‌ها", "پاسخ درست، ۱۰ امتیاز برای تو دارد")
            LinearProgressIndicator(progress = { (index + 1).toFloat() / questions.size }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Teal, trackColor = Panel)
            Text("سؤال ${index + 1} از ${questions.size}", color = Muted, modifier = Modifier.padding(vertical = 16.dp))
            Text(q.text, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
            Spacer(Modifier.height(18.dp))
            q.options.forEachIndexed { i, option ->
                val bg = when {
                    answered && i == q.answer -> Teal.copy(alpha = 0.22f)
                    answered && i == selected -> Color(0xFF8B3A45).copy(alpha = 0.35f)
                    selected == i -> Teal.copy(alpha = 0.15f)
                    else -> Panel
                }
                Card(Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable(enabled = !answered) { selected = i }, colors = CardDefaults.cardColors(containerColor = bg), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(listOf("الف", "ب", "ج", "د")[i], color = Teal, fontWeight = FontWeight.Bold)
                        Text(option, color = Color.White, modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
                        if (answered && i == q.answer) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Teal)
                    }
                }
            }
            if (answered) {
                Text(q.explanation, color = Muted, fontSize = 13.sp, lineHeight = 21.sp, modifier = Modifier.padding(vertical = 12.dp))
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    if (!answered && selected >= 0) {
                        answered = true
                        if (selected == q.answer) { score += 10; onEarn(10) }
                    } else if (answered) {
                        if (index == questions.lastIndex) finished = true
                        else { index++; selected = -1; answered = false }
                    }
                },
                enabled = if (!answered) selected >= 0 else true,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal, disabledContainerColor = Panel)
            ) { Text(if (!answered) "ثبت پاسخ" else if (index == questions.lastIndex) "مشاهده نتیجه" else "سؤال بعدی", color = Navy, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun ProfileScreen(points: Int, completed: Int) {
    Column(Modifier.fillMaxSize()) {
        Header("پروفایل من", "گزارش مسیر یادگیری در رایانک")
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("👤", fontSize = 48.sp)
                Text("دانشجوی رایانک", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(levelName(points), color = Teal, fontSize = 16.sp)
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stat(points.toString(), "امتیاز")
                    Stat(completed.toString(), "پاسخ ثبت‌شده")
                }
            }
        }
        Text("سطح‌ها", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
        listOf("تازه‌کار" to "۰ تا ۹۹ امتیاز", "کاوشگر" to "۱۰۰ تا ۲۹۹ امتیاز", "ماهر" to "۳۰۰ تا ۵۹۹ امتیاز", "استاد رایانه" to "۶۰۰ امتیاز به بالا").forEach {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(it.first, color = Color.White)
                Text(it.second, color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Teal, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Muted, fontSize = 12.sp)
    }
}

fun levelName(points: Int): String = when {
    points >= 600 -> "استاد رایانه"
    points >= 300 -> "ماهر"
    points >= 100 -> "کاوشگر"
    else -> "تازه‌کار"
}

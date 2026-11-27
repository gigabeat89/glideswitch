# GlideSwitch 1.5.6

<img src="artwork/icon.png" width="80" alt="GlideSwitch icon">

Download: [APK 1.5.6](https://github.com/gigabeat89/glideswitch/releases/download/v1.5.6/glideswitch.apk) | [Release files](https://github.com/gigabeat89/glideswitch/releases/tag/v1.5.6)

เปลี่ยนภาษาบน Huawei Glide keyboard ด้วยปุ่ม [Caps], [Esc], [Ctrl + Space] หรือ [Alt + Shift]

## ติดตั้งและตั้งค่า

1. Install `glideswitch.apk`
2. ต่อ HUAWEI Glide Keyboard และเปิด **GlideSwitch**
3. แตะ **ตั้งค่าคีย์บอร์ดจริง** เพื่อเลือกรูปแบบในหน้าตั้งค่าระบบ (Physical keyboard settings)
4. ใต้หัวข้อ **รูปแบบแป้นพิมพ์** แตะ **HUAWEI Glide Keyboard** แล้วแตะ **เพิ่ม** (Add)
5. เลือกรูปแบบที่ต้องการตามตารางด้านล่าง และเอาเครื่องหมายออกจากรูปแบบอื่น
6. แตะ **เครื่องหมาย ✓ มุมขวาบน** เพื่อบันทึก
7. ในหน้าต่างเลือกรูปแบบ ให้เลือกรูปแบบที่ตั้งไว้ แทน **อัตโนมัติ** (Automatic)
8. ลองทดสอบการสลับไทย–อังกฤษ

| รูปแบบ | ปุ่มสลับภาษา | ผลต่อปุ่มเดิม |
|---|---|---|
| GlideSwitch — Caps | Caps | Ctrl + Caps เปิด/ปิด Caps Lock |
| GlideSwitch — Esc | Esc | Ctrl + Esc ใช้คำสั่ง Esc |
| GlideSwitch — Ctrl + Space | Ctrl + Space | Caps และ Esc ทำงานตามปกติ |
| GlideSwitch — Alt + Shift | Alt + Shift / Shift + Alt | Caps และ Esc ทำงานตามปกติ |

ทดสอบจาก Huawei Matepad Pro 12.2 2025

## การใช้งาน

- กดปุ่มที่เลือกเพื่อสลับไทย–อังกฤษ ใช้ Shift เพื่อพิมพ์ตัวใหญ่หรืออักขระ Shift ของแต่ละภาษา
- Ctrl+Space ถูกปิดขณะใช้รูปแบบ GlideSwitch เพื่อไม่ให้ระบบสลับออกไปยังรูปแบบอัตโนมัติ ช่องว่างปกติและ Shift+Space ยังใช้ได้
- เมื่อเลือก Esc กด Caps Lock เพื่อเปิด–ปิดตัวพิมพ์ใหญ่ภาษาอังกฤษตามปกติ ภาษาไทยไม่เปลี่ยนเมื่อกด Caps Lock และยังใช้ Shift พิมพ์อักขระชั้น Shift ได้
- เมื่อเลือก Caps ปุ่ม Caps ใช้สลับภาษา และ Ctrl + Caps เปิด/ปิด Caps Lock เพื่อพิมพ์อังกฤษตัวใหญ่โดยไม่เปลี่ยนภาษา
- เมื่อเลือก Esc ใช้ Ctrl + Esc เพื่อเรียกคำสั่ง Esc เดิมโดยไม่เปลี่ยนภาษา
- เมื่อ Caps Lock เปิด ใช้ Shift ร่วมกับตัวอักษรอังกฤษเพื่อพิมพ์ตัวเล็ก ภาษาไทยไม่เปลี่ยนเมื่อเปิด Caps Lock
- รุ่น Lite ไม่มีการกดค้างเปิด Caps Lock หรือการควบคุมไฟ Caps เพิ่มเติม
- ไม่ต้องเปิดแอปค้างไว้หรือเริ่มตัวช่วยหลังรีสตาร์ต แต่ต้องเก็บแอปติดตั้งไว้ เพราะ Android อ่านรูปแบบคีย์บอร์ดจากแอป
- ปุ่ม **ภาษาและแป้นพิมพ์** เปิดหน้าตั้งค่าภาษาของเครื่อง บน Huawei ที่ทดสอบเปิดหน้ารวมภาษาและแป้นพิมพ์ บนอุปกรณ์ที่ไม่รองรับหน้านี้จะเปิดหน้าตั้งค่าวิธีป้อนข้อมูลแทน

## ป้ายภาษา

เปิดหรือปิด **ป้ายภาษา** ได้ในแอป ป้ายจะแสดงประมาณหนึ่งวินาทีเมื่อกดปุ่มสลับภาษา และปรับความโปร่งใสพื้นหลังได้ 0–100%

หากต้องการใช้ป้ายภาษา ให้แตะ **ตั้งค่าการช่วยการเข้าถึง** → **บริการที่ติดตั้ง** → **GlideSwitch — การแสดงภาษา** แล้วเปิดบริการ จากนั้นกลับมาเปิดป้ายภาษาในแอป ชื่อเมนูอาจต่างกันตามเครื่อง

การสลับภาษายังใช้งานได้เมื่อปิดบริการ ป้ายภาษาไม่อ่านข้อความบนหน้าจอหรือเก็บประวัติการพิมพ์

## สิ่งที่เปลี่ยนใน 1.5.6

- แก้ปัญหาบน WPS Office PC (Huawei PC Engine / `com.huawei.hsl`) ที่กด Caps เพื่อสลับภาษาแล้วกลายเป็นตัวพิมพ์ใหญ่ และช่วยให้พิมพ์ภาษาไทยได้ถูกต้องเมื่อเปิดบริการการช่วยการเข้าถึงของ GlideSwitch

## สิ่งที่เปลี่ยนใน 1.5.5

- เพิ่มรูปแบบ `GlideSwitch — Ctrl + Space` และ `GlideSwitch — Alt + Shift`
- เพิ่มปุ่มตรวจสอบอัปเดตจาก GitHub Release ล่าสุด (ทำงานเฉพาะเมื่อผู้ใช้กด)

## สิ่งที่เปลี่ยนใน 1.5.4

- เพิ่มฟังก์ชันป้ายภาษา

## สิ่งที่เปลี่ยนใน 1.4.9

- Aligned English and Thai Fn/Shift symbol instructions in two rows per language.
- โหมด Caps: Ctrl + Caps เปิด/ปิด Caps Lock โดยไม่สลับภาษา
- โหมด Esc: Ctrl + Esc เรียกคำสั่ง Esc โดยไม่สลับภาษา
- เพิ่มคำแนะนำคีย์ลัดสำหรับหน้าที่เดิมในหน้าแอป ทั้งไทยและอังกฤษ


## คืนค่าคีย์บอร์ดเดิม

กลับไปหน้ารูปแบบแป้นพิมพ์ เลือกรูปแบบมาตรฐานของระบบแทน GlideSwitch แล้วบันทึก จากนั้นถอนติดตั้ง GlideSwitch ได้

## ข้อมูลสำหรับแก้ไขซอร์ส

APK ประกาศรูปแบบคีย์บอร์ด Android สองแบบ ทั้งสองแบบใช้สถานะ SCROLL_LOCK เลือกภาษาไทย และ CAPS_LOCK เลือกตัวใหญ่ภาษาอังกฤษแยกกัน รูปแบบ Caps แมป scan code 58 เป็น SCROLL_LOCK แล้วใช้ Ctrl replacement เป็น CAPS_LOCK ส่วนรูปแบบ Esc แมป scan code 1 เป็น SCROLL_LOCK และใช้ Ctrl replacement เป็น ESCAPE โดย Ctrl ของคีย์ลัดนี้ถูกนำออกจากเหตุการณ์ปุ่มที่แทนที่ เพื่อให้ได้คำสั่งเดิมโดยไม่เปลี่ยนภาษา scan code 41 ยังคงเป็น GRAVE สำหรับ Fn/Shift บน Glide

Android รองรับสถานะ scrolllock และ capslock แยกกันใน [ไฟล์ Key Character Map](https://source.android.com/docs/core/interaction/input/key-character-map-files)

Ctrl+Space ถูกแมปเป็น FUNCTION ที่ไม่มีตัวอักษรเพื่อหยุดการสลับ physical layout (ยกเว้นโปรไฟล์ Ctrl + Space ที่ใช้สลับภาษา) ไม่มี Input Method หรือโปรเซสตัวช่วย ADB สิทธิ์ `INTERNET` ใช้เฉพาะเมื่อผู้ใช้กดตรวจสอบอัปเดตจาก GitHub Release ล่าสุด ส่วน Accessibility service ใช้เฉพาะป้ายภาษาเสริมตามที่ผู้ใช้เปิด

ใช้ character maps ภาษาอังกฤษและไทยจากไฟล์ระบบของเครื่องที่ทดสอบ พร้อมใบอนุญาต AOSP ในซอร์ส

Validated on the tablet: both layouts passed 752 character/modifier checks in total, native Ctrl replacement and Ctrl+Space checks. The user confirmed Ctrl + Caps and Ctrl + Esc in 1.4.7. A complete Ctrl-down, Esc-down/up, Ctrl-up sequence closed the dialog without changing language or Caps Lock state. Keyboard maps in 1.5.4 are unchanged from 1.4.9.

ไฟล์ `glideswitch-source.zip` มี Java, Manifest, resources, KCM, ตัวสร้าง layout และ build script ไม่มีคีย์ลงนามส่วนตัว การสร้างใช้ JDK 21, Android SDK Platform 32 และ Build Tools 36.0.0 โดยกำหนดตำแหน่ง Android SDK ตาม `BUILDING.md` หากสร้างด้วยคีย์ใหม่ จะติดตั้งทับ APK เดิมไม่ได้ ต้องถอนตัวเดิมก่อนและตั้งค่า layout ใหม่

เป็นแอปทดลองส่วนตัว ไม่ใช่แอปจาก Huawei หรือ Google การใช้เครื่องหรือคีย์บอร์ดรุ่นอื่นยังต้องตรวจความเข้ากันได้


วิธีสร้าง APK จากซอร์ส: [BUILDING.md](BUILDING.md)

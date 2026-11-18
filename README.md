# GlideSwitch 1.4.9

<img src="artwork/icon.png" width="80" alt="GlideSwitch icon">

Download: [APK 1.4.9](https://github.com/gigabeat89/huawei-caps-lite/releases/download/v1.4.9/glideswitch.apk) | [Release files](https://github.com/gigabeat89/huawei-caps-lite/releases/tag/v1.4.9)

ใช้ Gboard เดิม ไม่ต้องใช้ ADB, คอมพิวเตอร์, root หรือ Accessibility ในการติดตั้งและใช้งาน ข้อความในแอปใช้ภาษาตามระบบ: ไทยเมื่อ OS เป็นไทย และอังกฤษสำหรับภาษาอื่น

## ติดตั้งและตั้งค่า

1. เปิดไฟล์ `glideswitch.apk` บนแท็บเล็ตแล้วติดตั้ง หาก Android ถาม ให้อนุญาตแหล่งที่เปิดไฟล์ติดตั้งนั้น
2. ต่อ HUAWEI Glide Keyboard และเปิด **GlideSwitch**
3. แตะ **ตั้งค่าคีย์บอร์ดจริง** เพื่อเลือก Caps หรือ Esc ในหน้าตั้งค่าระบบ (Physical keyboard settings)
4. ใต้หัวข้อ **รูปแบบแป้นพิมพ์** แตะ **HUAWEI Glide Keyboard** แล้วแตะ **เพิ่ม** (Add)
5. เลือกเพียงหนึ่งรูปแบบจากตารางด้านล่าง และเอาเครื่องหมายออกจากรูปแบบอื่น
6. แตะ **เครื่องหมาย ✓ มุมขวาบน** เพื่อบันทึก อย่ากดย้อนกลับก่อนบันทึก
7. ในหน้าต่างเลือกรูปแบบ ให้เลือกรูปแบบที่ตั้งไว้ แทน **อัตโนมัติ** (Automatic)
8. กลับมาแอปเพื่อตรวจชื่อรูปแบบปัจจุบัน แล้วลองพิมพ์ในช่องทดลองพิมพ์เพื่อทดสอบการสลับไทย–อังกฤษ

| รูปแบบ | ปุ่มสลับภาษา | ผลต่อปุ่มเดิม |
|---|---|---|
| GlideSwitch — Caps | Caps | Ctrl + Caps เปิด/ปิด Caps Lock; Esc ใช้คำสั่งเดิม |
| GlideSwitch — Esc | Esc | Ctrl + Esc ใช้คำสั่ง Esc; Caps Lock เปิด/ปิดตัวพิมพ์ใหญ่ตามเดิม |

แอปไม่มี dropdown เลือกปุ่ม ให้เลือก Caps หรือ Esc ในหน้าตั้งค่าคีย์บอร์ดของ Android โดยเปิดใช้งานเพียงหนึ่งรูปแบบ ป้ายสถานะในแอปจะแสดงรูปแบบที่ระบบใช้อยู่จริง

ชื่อเมนูอาจต่างกันตามอุปกรณ์ ขั้นตอนอ้างอิง Huawei MRDI-W09 ที่ใช้ทดสอบ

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

## สิ่งที่เปลี่ยนใน 1.4.9

- Added a subtle About link; app introduction, version, terms, local license/notice viewer and email contact are on the About page.
- Contact opens an email app addressed to gigabeat.is@gmail.com; it never sends automatically.
- Aligned English and Thai Fn/Shift symbol instructions in two rows per language.

- Renamed the app and keyboard layout labels to GlideSwitch.
- Added a minimal launcher icon and SVG artwork.

- โหมด Caps: Ctrl + Caps เปิด/ปิด Caps Lock โดยไม่สลับภาษา
- โหมด Esc: Ctrl + Esc เรียกคำสั่ง Esc โดยไม่สลับภาษา
- เพิ่มคำแนะนำคีย์ลัดสำหรับหน้าที่เดิมในหน้าแอป ทั้งไทยและอังกฤษ
- คงหน้าใหม่ ช่องทดลองพิมพ์ และวิธีพิมพ์เครื่องหมายด้วย Fn/Shift

## ปุ่ม Esc / ` / ~ บน Glide ที่ทดสอบ

ตรวจรหัสจากคีย์บอร์ดจริงและไฟล์ระบบแล้ว เมื่ออยู่ภาษาอังกฤษ:

- กดปกติ: Esc (scan code 1); ในโหมด Esc ของแอปใช้สลับภาษา และในโหมด Caps เป็นคำสั่ง Esc ตามระบบ
- Fn + ปุ่มนี้: ส่ง GRAVE (scan code 41) เพื่อพิมพ์ `
- Shift + ปุ่มนี้: ส่ง GRAVE พร้อม Shift เพื่อพิมพ์ ~
- Fn + Shift + ปุ่มนี้: ส่ง GRAVE พร้อม Shift เช่นกัน
- เมื่ออยู่ภาษาไทย ปุ่ม GRAVE ของผังไทยพิมพ์ _ และ Shift พิมพ์ % ตามผังภาษาไทยเดิม

การกด Esc ค้างประมาณ 1.9 วินาทีที่ทดสอบยังส่งรหัส Esc เดิม ไม่เปลี่ยนเป็น GRAVE รุ่น Lite ใช้ไฟล์ layout ที่เลือกพฤติกรรมตามปุ่มและ modifier จึงยังไม่รองรับการแยกกดสั้นสลับภาษา / กดค้างพิมพ์เครื่องหมาย ไม่มีการเพิ่มตัวช่วย Accessibility หรือ ADB สำหรับฟังก์ชันนี้ ใช้ Fn/Shift ตามวิธีเดิมได้

หากอัปเดตจากรุ่นเก่า ต้องเลือกรูปแบบ GlideSwitch ใหม่ตามขั้นตอนด้านบน หากเคยใช้แอป **Huawei Caps Language** รุ่น ADB ให้ปิดบริการ Accessibility และหยุดตัวช่วยของรุ่นนั้นก่อนใช้ Lite

## คืนค่าคีย์บอร์ดเดิม

กลับไปหน้ารูปแบบแป้นพิมพ์ เลือกรูปแบบมาตรฐานของระบบแทน GlideSwitch แล้วบันทึก จากนั้นถอนติดตั้ง GlideSwitch ได้

## ข้อมูลสำหรับแก้ไขซอร์ส

APK ประกาศรูปแบบคีย์บอร์ด Android สองแบบ ทั้งสองแบบใช้สถานะ SCROLL_LOCK เลือกภาษาไทย และ CAPS_LOCK เลือกตัวใหญ่ภาษาอังกฤษแยกกัน รูปแบบ Caps แมป scan code 58 เป็น SCROLL_LOCK แล้วใช้ Ctrl replacement เป็น CAPS_LOCK ส่วนรูปแบบ Esc แมป scan code 1 เป็น SCROLL_LOCK และใช้ Ctrl replacement เป็น ESCAPE โดย Ctrl ของคีย์ลัดนี้ถูกนำออกจากเหตุการณ์ปุ่มที่แทนที่ เพื่อให้ได้คำสั่งเดิมโดยไม่เปลี่ยนภาษา scan code 41 ยังคงเป็น GRAVE สำหรับ Fn/Shift บน Glide

Android รองรับสถานะ scrolllock และ capslock แยกกันใน [ไฟล์ Key Character Map](https://source.android.com/docs/core/interaction/input/key-character-map-files)

Ctrl+Space ถูกแมปเป็น FUNCTION ที่ไม่มีตัวอักษรเพื่อหยุดการสลับ physical layout ไม่มี Input Method, Accessibility service, สิทธิ์อินเทอร์เน็ต หรือโปรเซสตัวช่วยในแอป

ใช้ character maps ภาษาอังกฤษและไทยจากไฟล์ระบบของเครื่องที่ทดสอบ พร้อมใบอนุญาต AOSP ในซอร์ส

Validated on the tablet: both layouts passed 752 character/modifier checks in total, native Ctrl replacement and Ctrl+Space checks. The user confirmed Ctrl + Caps and Ctrl + Esc in 1.4.7. A complete Ctrl-down, Esc-down/up, Ctrl-up sequence closed the dialog without changing language or Caps Lock state. Keyboard maps are unchanged in 1.4.9.

ไฟล์ `glideswitch-source.zip` มี Java, Manifest, resources, KCM, ตัวสร้าง layout และ build script ไม่มีคีย์ลงนามส่วนตัว การสร้างใช้ JDK 21, Android SDK Platform 32 และ Build Tools 36.0.0 โดยกำหนดตำแหน่ง Android SDK ตาม `BUILDING.md` หากสร้างด้วยคีย์ใหม่ จะติดตั้งทับ APK เดิมไม่ได้ ต้องถอนตัวเดิมก่อนและตั้งค่า layout ใหม่

เป็นแอปทดลองส่วนตัว ไม่ใช่แอปจาก Huawei หรือ Google การใช้เครื่องหรือคีย์บอร์ดรุ่นอื่นยังต้องตรวจความเข้ากันได้


วิธีสร้าง APK จากซอร์ส: [BUILDING.md](BUILDING.md)

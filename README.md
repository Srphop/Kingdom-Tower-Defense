# Kingdom Tower Defense

เกมวางป้อมป้องกันปราสาทที่เขียนด้วย Java และ JavaFX เป็นโปรเจกต์รายวิชา **2110215 Programming Methodology**

กองทัพมอนสเตอร์จะเดินตามถนนจากประตูด้านซ้ายล่างไปหาปราสาทด้านขวาบน ผู้เล่นต้องใช้ทองสร้างป้อมข้างถนนเพื่อยิงมอนสเตอร์ก่อนถึงปราสาท เกมมี 10 เวฟ เวฟสุดท้ายเป็นบอสมังกร

![หน้าเมนู](docs/menu.jpg)

| การเล่น | บอสเวฟสุดท้าย |
| :---: | :---: |
| ![การเล่น](docs/gameplay.jpg) | ![บอส](docs/boss.jpg) |

## คลิปนำเสนอ

[ดาวน์โหลดคลิปนำเสนอ (MP4)](https://github.com/Srphop/Kingdom-Tower-Defense/releases/download/v1.0/KingdomTowerDefense_final_v4.mp4) หรือดูทั้งหมดในหน้า [Releases](https://github.com/Srphop/Kingdom-Tower-Defense/releases/tag/v1.0)

## ผู้จัดทำ

| ชื่อ | รหัสนิสิต |
| :---- | :---- |
| Siraphop Trirat | 6832233121 |
| Puripat Promkeaw | 6832181121 |

## ฟีเจอร์

- ป้อม 6 แบบ ได้แก่ Archer, Cannon, Ballista, Ice, Fire และ Lightning ปลดล็อกตามเวฟ และอัปเกรดได้ถึงเลเวล 3
- ศัตรู 5 แบบ ได้แก่ Undead Soldier, Skeleton Archer, Dark Knight, Demon Brute และบอส Inferno Dragon แต่ละแบบมีความสามารถต่างกัน
- สถานะพิเศษ: ทำให้ช้า, ติดไฟ และสตั้น
- เร่งความเร็ว x2, หยุดเกม, ซูมและเลื่อนแผนที่ และโหมดเต็มจอ (F11)
- มีเพลง เสียงเอฟเฟกต์ และแอนิเมชัน ปรับระดับเสียงได้ในหน้า Settings

## วิธีเปิดเกม

ต้องมี Java (JDK หรือ JRE) เวอร์ชัน 25 ขึ้นไป ไม่ต้องติดตั้ง JavaFX แยก

1. สร้างไฟล์ jar: เปิดโปรเจกต์ใน IntelliJ แล้วกด Gradle → Tasks → build → **jar**
2. ไฟล์จะอยู่ที่ `build/libs/TowerDefense.jar`
3. ดับเบิลคลิกไฟล์ jar หรือสั่ง `java -jar TowerDefense.jar`

## วิธีเล่นโดยย่อ

1. กดปุ่มป้อมในหัวข้อ BUILD แล้วคลิกบนพื้นหญ้าเพื่อวาง วงสีเขียวแปลว่าวางได้ วงสีแดงแปลว่าวางไม่ได้
2. กด **START WAVE** เพื่อเริ่มเวฟ ป้อมจะยิงศัตรูในระยะเอง
3. คลิกป้อมที่สร้างแล้วเพื่ออัปเกรด (UP) หรือขาย (SELL)
4. ผ่านครบ 10 เวฟจะชนะ ถ้าชีวิตหมดจะแพ้

## โครงสร้างโปรแกรม

| Package | หน้าที่ |
| :---- | :---- |
| `application` | จุดเริ่มโปรแกรม |
| `gui` | หน้าจอและปุ่มทั้งหมด |
| `logic` | กติกาและสถานะของเกม แยกจากหน้าจอ |
| `entity` | ของทุกอย่างบนแผนที่ แบ่งเป็น base, tower, enemy, bullet, effect |
| `utils` | โหลดรูปภาพ เสียง และช่วยจัดการสี |

แนวคิด OOP ที่ใช้:

- **Inheritance:** ทุกอย่างบนแผนที่สืบทอดจาก `Entity` แล้วแยกเป็น `Tower`, `Enemy`, `Bullet`, `Effect`
- **Interface:** `Updatable`, `Renderable`, `Damageable`, `Upgradable`
- **Polymorphism:** ป้อม ศัตรู และกระสุนแต่ละแบบ override เมธอด เช่น `createBullet`, `takeDamage`, `onHit`
- **Access modifier:** ฟิลด์เป็น `private` เข้าถึงผ่าน getter/setter และเมธอดที่ให้เฉพาะคลาสลูกใช้เป็น `protected`

![UML](docs/uml_overview.png)

UML ฉบับเต็มทุกคลาสอยู่ที่ `src/main/resources/UML.png` และ `UML.svg`

## การทดสอบ

มี JUnit 5 ทั้งหมด 29 ไฟล์ 129 เทส ครอบคลุมส่วนตรรกะของเกม รันได้ที่ Gradle → Tasks → verification → **test**

## Javadoc

https://srphop.github.io/Kingdom-Tower-Defense/javadoc/index.html

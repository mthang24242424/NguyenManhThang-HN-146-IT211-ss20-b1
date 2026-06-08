# Employee Management Security Module

Module nay cai dat bao mat stateless cho he thong quan ly nhan su bang Spring Boot, Spring Security, Spring Data JPA va JWT. Du lieu mau duoc seed khi chay ung dung: `admin/admin123`, quyen `ROLE_ADMIN` va `ROLE_EMPLOYEE`.

## API chinh

- `POST /api/auth/login`: nhan `username`, `password`, xac thuc bang Spring Security, sinh dong thoi Access Token va Refresh Token. Danh sach role trong payload Access Token duoc trich xuat bang Stream API.
- `POST /api/auth/refresh`: nhan `refreshToken`, kiem tra chu ky JWT va trang thai trong bang `tokens`, sau do cap Access Token moi.
- `POST /api/auth/logout`: thu hoi toan bo token con hieu luc cua employee hien tai bang Stream API, cap nhat `revoked = true`, `expired = true`, khong xoa cung du lieu.
- `GET /api/employees/me`: API nghiep vu mau, bat buoc gui Access Token trong header `Authorization: Bearer <token>`.

## Ghi chu cau hinh

Ung dung dang cau hinh MySQL tai `src/main/resources/application.properties`. Neu dung database khac, doi `spring.datasource.*` va JDBC driver tuong ung. Hibernate dang de `ddl-auto=update` de tu tao bang trong qua trinh hoc tap.

## Bao cao tich hop

Access Token va Refresh Token khac nhau o muc dich va vong doi. Access Token co thoi gian song ngan, duoc gui kem moi request de truy cap API nghiep vu, nen phu hop luu tam thoi o memory phia client hoac noi co the kiem soat tot. Refresh Token co thoi gian song dai hon, chi dung de xin cap Access Token moi, vi vay can duoc luu an toan hon, vi du HttpOnly Secure Cookie hoac secure storage tuy loai client.

Neu bi lo Access Token, ke tan cong co the goi API cho den khi token het han. Trong module nay, filter khong chi kiem tra chu ky va expiration cua JWT ma con truy van bang `tokens`; khi logout hoac thu hoi khan cap, co `revoked = true` se lam Access Token cu mat hieu luc ngay lap tuc. Neu bi lo Refresh Token, rui ro lon hon vi co the xin Access Token moi trong nhieu ngay. Bang `tokens` giup he thong thu hoi Refresh Token bang cach gan `revoked`/`expired`, giu lai ban ghi phuc vu audit log va khong can hard delete.

<!DOCTYPE html>
<html lang="uk">
<body style="margin:0; padding:24px; background:#f2f4f3; font-family:Arial,sans-serif; color:#222;">
  <div style="max-width:560px; margin:0 auto; background:#ffffff; border:1px solid #d5ddd9; border-radius:8px; padding:24px;">
    <img src="${logoUrl}" style="width:150px; margin-bottom:20px;" alt="BookApp">
    <h1 style="font-size:22px; margin:0 0 16px; color:#2f5d50;">До каталогу додано книгу</h1>
    <div style="background:#eef4f1; border:1px solid #b8cdc4; border-radius:6px; padding:16px;">
      <p style="margin:0 0 8px;"><b>Назва:</b> ${title}</p>
      <p style="margin:0 0 8px;"><b>Автор:</b> ${author}</p>
      <p style="margin:0 0 8px;"><b>Рік:</b> ${year?c}</p>
      <p style="margin:0;"><b>Додано:</b> ${added}</p>
    </div>
    <#if year < 2000>
    <p style="color:#a36b00;"><b>Раритетне видання!</b></p>
    </#if>
    <p style="margin:24px 0 0; padding-top:12px; border-top:1px solid #d5ddd9; font-size:12px; color:#666;">BookApp © ${currentYear?c}</p>
  </div>
</body>
</html>

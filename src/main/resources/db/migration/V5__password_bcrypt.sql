/* Hashes BCrypt (coste 10) de las claves de desarrollo:
   admin    / Admin123*
   tesorero / Tesorero123*
   No editar V4: ese script deja el marcador PENDIENTE_HASH. */

UPDATE usuario
SET password_hash = '$2a$10$kofMi7.6opRW1Xfag8kjlOFXjbVLafua.Z56llcQVgVi9CVVLw8Wa'
WHERE username = 'admin';

UPDATE usuario
SET password_hash = '$2a$10$Sle.PRtCuFMksGcPUiijd.HBTROXrQc4P5Tt640p42rA0.gO9qs92'
WHERE username = 'tesorero';

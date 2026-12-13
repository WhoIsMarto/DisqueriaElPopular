SET NAMES utf8mb4;
USE disqueria;

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
    ('12345678-5', 'Valeria Contreras Mena',  '987650101'),
    ('15432876-9', 'Sebastián Mardones Pino', '987650102'),
    ('18765432-7', 'Antonia Bravo Leiva',     '987650103'),
    ('9876543-3',  'Joaquín Salinas Mora',    '987650104'),
    ('20123456-5', 'Constanza Ibáñez Vera',   '987650105');

INSERT INTO lanzamiento (codigo, tipo, titulo, artista, anio_edicion, unidades, estado, rut_cliente) VALUES
    ('CD0302', 'CD', 'Cuentos de Barrio', 'Las Hermanas Lira', 1994, 4, 'Disponible', '15432876-9'),
    ('CD0415', 'CD', 'Mareas de Invierno', 'Banda Marejada', 2008, 3, 'Arrendado', '12345678-5'),
    ('DIG104', 'Formato digital', 'Autopista Sin Fin', 'Dúo Cometa', 2022, 10, 'Arrendado', '12345678-5'),
    ('FO0988', 'CD', 'Raíces', 'Quilla Norte', 2001, 6, 'Arrendado', '18765432-7'),
    ('JAZZ07', 'Vinilo', 'Medianoche en Santiago', 'Trío Alameda', 1962, 1, 'En revisión', '15432876-9'),
    ('LP2045', 'Vinilo', 'Rock del Puerto', 'Marea Alta', 1978, 2, 'Arrendado', '12345678-5'),
    ('MUS227', 'Formato digital', 'Cumbia en Cuarentena', 'Los Pregoneros', 2020, 20, 'Arrendado', '15432876-9'),
    ('PUNK88', 'Vinilo', 'Ruido Blanco', 'Los Zurdos', 1985, 0, 'Dado de baja', '9876543-3'),
    ('SOL305', 'Formato digital', 'Amanecer Eléctrico', 'Luz de Sol', 2023, 15, 'Disponible', '18765432-7'),
    ('VINL12', 'Vinilo', 'Noches de Neón', 'Los Faroles del Sur', 2019, 5, 'Arrendado', '12345678-5');

INSERT INTO vinilo (codigo, gramaje, velocidad_rpm, detalle_revision) VALUES
    ('JAZZ07', 200, 78, 'Carátula rota en la esquina superior'),
    ('LP2045', 120, 45, NULL),
    ('PUNK88', 150, 45, NULL),
    ('VINL12', 180, 33, NULL);

INSERT INTO cd (codigo, tipo_estuche, cantidad_discos, detalle_revision) VALUES
    ('CD0302', 'Jewel Case', 1, NULL),
    ('CD0415', 'Digipack', 3, NULL),
    ('FO0988', 'Edición especial', 2, NULL);

INSERT INTO formato_digital (codigo, calidad_audio, dias_licencia) VALUES
    ('DIG104', 'FLAC', 2),
    ('MUS227', 'MP3 320 kbps', 7),
    ('SOL305', 'WAV', 3);

/* Creación de SCHEMA */
CREATE SCHEMA schoolevents;

/* Creación de tablas */
CREATE TABLE curso(
	id serial primary key,
	nombre varchar(150) NOT NULL
);

CREATE TABLE usuario(
	id serial PRIMARY KEY,
	nombre varchar(150) NOT NULL,
	apellidos varchar(150) NOT NULL,
	rol int NOT NULL,
	email varchar(100) NOT NULL UNIQUE,
	contrasena varchar(100) NOT NULL,
	id_curso int REFERENCES curso(id) 
		ON DELETE SET NULL 
		ON UPDATE CASCADE,
	CONSTRAINT rol_valido CHECK(rol IN (0, 1, 2))
);

CREATE TABLE lugar(
	id serial PRIMARY KEY,
	nombre varchar(100) NOT NULL,
	aforo_max int NOT NULL,
	CONSTRAINT aforo_lugar_positivo CHECK(aforo_max >= 0)
);

CREATE TABLE categoria(
	id serial PRIMARY KEY,
	nombre varchar(50) NOT NULL,
	icono varchar(150) NOT NULL,
	color int NOT NULL,
	CONSTRAINT color_valido CHECK(color IN (0, 1, 2, 3, 4, 5))
);

CREATE TABLE evento(
	id serial PRIMARY KEY,
	titulo varchar(150) NOT NULL,
	descripcion text,
	foto varchar(150),
	fecha_hora_ini timestamp,
	fecha_hora_fin timestamp,
	fecha_hora_limite timestamp,
	estado int NOT NULL,
	aforo_max int,
	id_lugar int REFERENCES lugar(id)
		ON UPDATE CASCADE,
	id_categoria int REFERENCES categoria(id)
		ON UPDATE CASCADE,
	id_usuario_autor int NOT NULL REFERENCES usuario(id)
		ON UPDATE CASCADE,
	CONSTRAINT fecha_ini_fin_valida CHECK (fecha_hora_ini < fecha_hora_fin),	
	CONSTRAINT fecha_limite_ini_valida CHECK (fecha_hora_limite < fecha_hora_ini),
	CONSTRAINT fecha_limite_fin_valida CHECK (fecha_hora_limite < fecha_hora_fin),
	CONSTRAINT aforo_evento_positivo CHECK(aforo_max >= 0)
);

CREATE TABLE curso_evento(
	id_curso int REFERENCES curso(id) 
		ON DELETE CASCADE 
		ON UPDATE CASCADE,
	id_evento int REFERENCES evento(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE
);

CREATE TABLE usuario_inscrito_evento(
	id serial PRIMARY KEY,
	id_usuario int NOT NULL REFERENCES usuario(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE,
	id_evento int NOT NULL REFERENCES evento(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE,
	fecha_hora timestamp NOT NULL,
	en_espera boolean NOT NULL
);

CREATE TABLE usuario_interesado_evento(
	id_usuario int NOT NULL REFERENCES usuario(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE,
	id_evento int NOT NULL REFERENCES evento(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE
);

CREATE TABLE requisito(
	id serial PRIMARY KEY,
	descripcion text NOT NULL,
	id_evento int NOT NULL REFERENCES evento(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE
);

CREATE TABLE notificacion(
	id serial PRIMARY KEY,
	fecha_hora timestamp NOT NULL,
	mensaje text NOT NULL,
	leida boolean NOT NULL DEFAULT FALSE,
	id_evento int REFERENCES evento(id)
		ON DELETE SET NULL
		ON UPDATE CASCADE
);

CREATE TABLE notificacion_usuario(
	id_usuario int NOT NULL REFERENCES usuario(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE,
	id_notificacion int NOT NULL REFERENCES notificacion(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE
);

CREATE TABLE publicacion(
	id serial PRIMARY KEY,
	texto text,
	fecha_hora timestamp NOT NULL,
	id_usuario int REFERENCES usuario(id)
		ON DELETE SET NULL
		ON UPDATE CASCADE,
	id_evento int NOT NULL REFERENCES evento(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE
);

CREATE TABLE foto_publicacion(
	id serial PRIMARY KEY,
	enlace varchar(150) NOT NULL,
	id_publicacion int NOT NULL REFERENCES publicacion(id)
		ON DELETE CASCADE
		ON UPDATE CASCADE
);

/* Inserción de datos */
INSERT INTO lugar (nombre, aforo_max) VALUES 
	('Salón de actos', 80),
	('Patio', 90),
	('Gimnasio', 70),
	('Biblioteca', 60),
	('Laboratorios', 50);

INSERT INTO categoria (nombre, icono, color) VALUES
	('Ciencia', 'flask', 0),
	('Deporte', 'football', 1),
	('Solidario', 'earth', 2),
	('Ocio', 'game-controller', 3),
	('Cultura', 'color-palette', 4),
	('Académico', 'school', 5);

INSERT INTO curso (nombre) VALUES
	('1º Primaria'),
	('2º Primaria'),
	('3º Primaria'),
	('4º Primaria'),
	('5º Primaria'),
	('6º Primaria'),
	('1º ESO'),
	('2º ESO'),
	('3º ESO'),
	('4º ESO'),
	('1º Bachillerato de Ciencias'),
	('2º Bachillerato de Ciencias'),
	('1ª Bachillerato de Humanidades'),
	('2º Bachillerato de Humanidades');

INSERT INTO usuario (nombre, apellidos, rol, email, contrasena, id_curso) VALUES
	('Lucía', 'Fernández Gómez', 2, 'lfernandez@salesianos.es', 'Lucia2026*', 7),
	('Pablo', 'Ruiz Martín', 2, 'pruiz@salesianos.es', 'Pablo#2026', 3),
	('Marta', 'Sánchez López', 2, 'msanchez@salesianos.es', 'Marta_2026', 10),
	('Carlos', 'Díaz Romero', 2, 'cdiaz@salesianos.es', 'Carlos.2026', 11),
	('Elena', 'Torres Vega', 2, 'etorres@salesianos.es', 'Elena!2026', 1),
	('Javier', 'Molina Ortiz', 2, 'jmolina@salesianos.es', 'Javi2026$', 13),
	('Ana', 'Camacho Barrio', 1, 'acamacho@salesianos.es', '123456', 14),
	('Juan', 'Escribano Coto', 2, 'jescribano@salesianos.es', '123456', 13),
	('Sofía', 'Jiménez Blanco',  0, 'sofiajimenez@gmail.com', 'Sofia2026%', NULL),
	('Daniel', 'Herrera Pons', 2, 'dherrera@salesianos.es', 'Dani*2026', 8),
	('Laura', 'Ramos Prieto', 1, 'lramos@salesianos.es', 'Laura+2026', 12),
	('Teresa', 'López Sánchez', 2, 'tlopez@salesianos.es', 'Teresa+2026', 5),
	('Jaime', 'Fuertes García', 2, 'jfuertes@salesianos.es', 'Jaime-2026', 12);

INSERT INTO evento (titulo, descripcion, foto, fecha_hora_ini, fecha_hora_fin, fecha_hora_limite, estado, aforo_max, id_lugar, id_categoria, id_usuario_autor) VALUES
	('Taller de experimentos científicos', 'Práctica de laboratorio con experimentos sencillos de química y física.', 'taller-experimentos.jpg', '2026-11-12 10:00', '2026-11-12 13:00', '2026-11-05 23:59', 0, 20, 5, 1, 9),
	('Torneo de fútbol sala', 'Torneo por equipos entre cursos de ESO y Bachillerato.', 'torneo-futsal.jpg', '2026-11-20 16:00', '2026-11-20 19:00', '2026-11-13 23:59', 0, 60, 3, 2, 11),
	('Festival solidario de Navidad', 'Actuaciones y venta de productos para recaudar fondos con fines benéficos.', 'festival-navidad.jpg', '2026-12-18 17:00', '2026-12-18 20:00', '2026-12-11 23:59', 0, 80, 1, 3, 7),
	('Jornada de bienvenida', 'Actividades de acogida para dar la bienvenida al nuevo curso.', 'jornada-bienvenida.jpg', '2026-09-18 10:00', '2026-09-18 13:00', '2026-09-15 12:00', 3, 90, 2, 6, 7),
	('Encuentro con autor', 'Club de lectura con la visita de un autor invitado.', 'encuentro-autor.jpg', '2026-10-22 17:00', '2026-10-22 18:30', '2026-10-15 23:59', 0, 40, 4, 5, 9),
	('Torneo de ajedrez', 'Competición de ajedrez por rondas para alumnos de Primaria y ESO.', 'torneo-ajedrez.jpg', '2026-09-25 16:00', '2026-09-25 19:00', '2026-09-21 23:59', 3, 30, 4, 2, 11),
	('Concurso de talentos', 'Espectáculo abierto con actuaciones de música, baile y magia.', 'concurso-talentos.jpg', '2027-02-12 17:00', '2027-02-12 20:00', '2027-02-05 23:59', 2, 80, 1, 4, 11),
	('Olimpiada matemática', 'Prueba de problemas de ingenio y lógica para alumnos de Bachillerato de Ciencias.', 'olimpiada-matematica.jpg', '2027-01-22 10:00', '2027-01-22 13:00', '2027-01-15 23:59', 0, 80, 1, 1, 9),
	('Carrera solidaria', 'Carrera por el patio donde cada vuelta se convierte en un donativo.', 'carrera-solidaria.jpg', '2027-03-14 09:30', '2027-03-14 13:00', '2027-03-05 23:59', 0, 90, 2, 3, 7),
	('Yincana de Carnaval', 'Pruebas y juegos por equipos con disfraces en el gimnasio.', 'yincana-carnaval.jpg', '2027-02-05 11:00', '2027-02-05 13:30', '2027-01-29 23:59', 1, 70, 3, 4, 7),
	('Charla de orientación', 'Discurso orientativo por parte del Jefe de Estudios para el alumnado de 4º ESO.', 'charla-orientación.jpg', '2026-11-12 10:00', '2026-11-12 13:00', '2026-11-05 23:59', 0, 30, 1, 6, 9);

INSERT INTO curso_evento (id_curso, id_evento) VALUES
	(7, 1), (8, 1),
	(10, 2), (11, 2), (13, 2),
	(1, 3), (2, 3), (3, 3), (4, 3), (5, 3), (6, 3),
	(1, 4), (7, 4),
	(13, 5), (14, 5),
	(5, 6), (6, 6),
	(3, 7),
	(11, 8), (12, 8),
	(5, 9), (6, 9),
	(7, 10), (8, 10);

INSERT INTO usuario_inscrito_evento (id_usuario, id_evento, fecha_hora, en_espera) VALUES
	(1,  1, '2026-10-20 09:15', false),
	(10, 1, '2026-10-22 12:40', false),
	(3,  2, '2026-11-03 10:05', false),
	(5,  3, '2026-11-25 11:30', false),
	(2,  3, '2026-11-27 08:50', false),
	(5,  4, '2026-09-10 09:00', false),
	(1,  4, '2026-09-11 13:20', false),
	(6,  5, '2026-10-05 16:45', false),
	(12, 6, '2026-09-16 10:10', false),
	(11, 8, '2027-01-08 12:00', false),
	(4,  8, '2027-01-09 09:30', false),
	(10, 10, '2027-01-20 15:00', false),
	(13, 8, '2027-02-01 16:55', true);

INSERT INTO usuario_interesado_evento (id_usuario, id_evento) VALUES
	(1, 4),
	(3, 1),
	(4, 8),
	(6, 5),
	(10, 10),
	(12, 9),
	(11, 8),
	(2, 3);

INSERT INTO requisito (descripcion, id_evento) VALUES
	('Traer bata de laboratorio y gafas de protección.', 1),
	('Llevar zapatillas deportivas y ropa cómoda.', 2),
	('Traer un alimento no perecedero como donativo.', 3),
	('Autorización firmada por los tutores legales.', 4),
	('Haber leído previamente el libro del autor invitado.', 5),
	('Traer tablero propio si es posible; en caso contrario se facilitará.', 6),
	('Preparar una actuación de un máximo de 5 minutos.', 7),
	('Traer calculadora básica y material de escritura.', 8),
	('Recoger el dorsal previamente en secretaría.', 9),
	('Disfraz acorde con la temática del Carnaval.', 10);

INSERT INTO notificacion (fecha_hora, mensaje, id_evento) VALUES
	('2026-11-11 08:00', 'El evento “Taller de experimentos científicos” es mañana.', 1),
	('2026-11-06 09:00', '¡Plaza obtenida para “Torneo de fútbol sala”!', 2),
	('2026-12-04 09:00', 'Cambio de hora inicio del evento “Festival solidario de Navidad” a 17:00.', 3),
	('2026-09-14 08:30', 'El plazo de inscripción para el evento "Jornada de bienvenida" termina mañana.', 4),
	('2026-09-25 15:00', 'El evento “Torneo de ajedrez” empieza en 1 hora.', 6),
	('2027-02-01 08:00', 'El evento “Yincana de Carnaval” ha sido cancelado.', 10);

INSERT INTO notificacion_usuario (id_usuario, id_notificacion) VALUES
	(1,  1),
	(3,  2),
	(5,  3),
	(2,  3),
	(5,  4),
	(1,  4),
	(12, 5),
	(10, 6);

INSERT INTO publicacion (texto, fecha_hora, id_usuario, id_evento) VALUES
('¡Gran jornada de bienvenida! Conocí a mucha gente nueva.', '2026-09-18 13:30', 1,  4),
('Mi parte favorita fueron los juegos del patio.', '2026-09-19 09:10', 5,  4),
('Enhorabuena a todos los participantes del torneo de ajedrez.', '2026-09-25 19:45', 12,  6);

INSERT INTO foto_publicacion (enlace, id_publicacion) VALUES
('https://schoolevents.salesianos.es/img/bienvenida_01.jpg', 1),
('https://schoolevents.salesianos.es/img/bienvenida_02.jpg', 1),
('https://schoolevents.salesianos.es/img/bienvenida_03.jpg', 2),
('https://schoolevents.salesianos.es/img/bienvenida_04.jpg', 2),
('https://schoolevents.salesianos.es/img/ajedrez_01.jpg', 3),
('https://schoolevents.salesianos.es/img/ajedrez_02.jpg', 3),
('https://schoolevents.salesianos.es/img/ajedrez_03.jpg', 3);
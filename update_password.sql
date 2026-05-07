UPDATE usuarios SET password = '$2a$10$Nb1jfdYyEvXGE/m0r930kOi7eK2ZslovSUUtOXDbM/AVJHk/yu8hy' WHERE email = 'admin@agencia.com';
SELECT email, password FROM usuarios WHERE email='admin@agencia.com';

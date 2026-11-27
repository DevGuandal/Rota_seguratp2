-- Carga inicial (executada apenas na primeira criação do banco)

INSERT INTO cliente (cpf, nome, telefone, email) VALUES
    ('52998224725', 'Maria Souza',   '14999991234', 'maria@email.com'),
    ('11144477735', 'João Pereira',  '14988887777', 'joao.pereira@email.com'),
    ('12345678909', 'Ana Oliveira',  '11977776666', 'ana.oliveira@email.com');

INSERT INTO veiculo (placa, categoria, modelo, ano, quilometragem, status) VALUES
    ('ABC1D23', 'POPULAR', 'Fiat Mobi',       2023, 12000, 'DISPONIVEL'),
    ('JKL2M34', 'POPULAR', 'Chevrolet Onix',  2024,  4500, 'DISPONIVEL'),
    ('DEF4567', 'SEDAN',   'Honda Civic',     2022, 30500, 'DISPONIVEL'),
    ('MNO5678', 'SEDAN',   'Toyota Corolla',  2023, 18200, 'DISPONIVEL'),
    ('GHI8J90', 'SUV',     'Jeep Compass',    2024,  5000, 'DISPONIVEL'),
    ('PQR9S01', 'SUV',     'Hyundai Creta',   2023, 21000, 'DISPONIVEL');

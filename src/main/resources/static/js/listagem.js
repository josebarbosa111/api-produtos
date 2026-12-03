const tabela = document.getElementById('corpo-tabela');
const mensagem = document.getElementById('mensagem');
const atualizar = document.getElementById('atualizar');
const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

async function listarProdutos() {
    atualizar.disabled = true;
    mensagem.className = '';
    mensagem.textContent = 'Carregando produtos...';
    tabela.replaceChildren();
    try {
        const resposta = await fetch('/api/produtos', { method: 'GET', cache: 'no-store' });
        if (!resposta.ok) throw new Error('Falha na consulta. HTTP ' + resposta.status);
        const produtos = await resposta.json();
        for (const produto of produtos) {
            const linha = document.createElement('tr');
            for (const valor of [produto.id, produto.nome, moeda.format(produto.preco), produto.quantidade]) {
                const celula = document.createElement('td');
                celula.textContent = valor; // Não interpreta HTML informado pelo usuário.
                linha.appendChild(celula);
            }
            tabela.appendChild(linha);
        }
        mensagem.textContent = produtos.length ? `${produtos.length} produto(s) encontrado(s).` : 'Nenhum produto cadastrado.';
    } catch (erro) {
        mensagem.textContent = erro.message;
        mensagem.className = 'erro';
    } finally {
        atualizar.disabled = false;
    }
}
atualizar.addEventListener('click', listarProdutos);
listarProdutos();

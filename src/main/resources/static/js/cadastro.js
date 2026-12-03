const form = document.getElementById('form-produto');
const mensagem = document.getElementById('mensagem');
const botao = document.getElementById('salvar');

form.addEventListener('submit', async (evento) => {
    evento.preventDefault(); // Evita recarregar a página.
    const produto = {
        nome: document.getElementById('nome').value.trim(),
        preco: Number(document.getElementById('preco').value),
        quantidade: Number(document.getElementById('quantidade').value)
    };
    if (!produto.nome) {
        mensagem.textContent = 'Informe o nome do produto.';
        mensagem.className = 'erro';
        return;
    }
    botao.disabled = true;
    mensagem.className = '';
    mensagem.textContent = 'Salvando...';
    try {
        // URL relativa: funciona tanto no localhost quanto no Azure.
        const resposta = await fetch('/api/produtos', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(produto)
        });
        if (!resposta.ok) {
            if (resposta.status === 400) throw new Error('Dados inválidos. Revise os campos.');
            throw new Error('Não foi possível cadastrar. HTTP ' + resposta.status);
        }
        const salvo = await resposta.json();
        mensagem.textContent = `Produto cadastrado com sucesso! ID: ${salvo.id}.`;
        mensagem.className = 'sucesso';
        form.reset();
    } catch (erro) {
        mensagem.textContent = erro.message;
        mensagem.className = 'erro';
    } finally {
        botao.disabled = false;
    }
});

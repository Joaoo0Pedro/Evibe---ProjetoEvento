# Evibe - ProjetoEvento

## Sobre o projeto

O **Evibe** é um aplicativo Android desenvolvido como projeto acadêmico para a disciplina de desenvolvimento de aplicativos.

O objetivo é ajudar os usuários a organizar seus eventos e registrar experiências, reunindo informações sobre eventos, previsão do tempo e uma galeria de fotos.

## Funcionalidades

- **Cadastro de eventos:** permite cadastrar eventos com nome, data, cidade, estado e valor.
- **Edição e exclusão:** permite atualizar ou remover eventos cadastrados.
- **Eventos salvos:** reúne os eventos registrados pelo usuário.
- **Previsão do tempo:** consulta a previsão para a data e localização do evento.
- **Galeria de experiências:** permite tirar fotos com a câmera ou selecionar imagens da galeria do dispositivo.
- **Avaliações:** permite adicionar notas de 1 a 5 estrelas e comentários às experiências.
- **Persistência de dados:** mantém os eventos e as experiências salvos mesmo após fechar o aplicativo.

## Tecnologias utilizadas

- Kotlin
- Jetpack Compose
- Android Studio
- Room Database
- DataStore Preferences
- Retrofit
- Gson
- API Open-Meteo

## Armazenamento de dados

O aplicativo utiliza:

- **Room:** para armazenar eventos e experiências publicados na galeria.
- **DataStore:** para salvar a última aba acessada pelo usuário.

## API de previsão do tempo

O Evibe utiliza a API gratuita **Open-Meteo** para consultar informações meteorológicas de acordo com a cidade, estado e data do evento.

A consulta depende da disponibilidade de previsão fornecida pela API.

Site: https://open-meteo.com/

## Como executar o projeto

1. Clone este repositório.
2. Abra o projeto no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Execute o aplicativo em um emulador ou dispositivo Android.

## Objetivo acadêmico

O projeto foi desenvolvido com o objetivo de aplicar na prática
os conhecimentos adquiridos durante o curso de Análise e
Desenvolvimento de Sistemas, utilizando recursos de desenvolvimento
Android, armazenamento local e consumo de API externa.

## Desenvolvedor

Projeto acadêmico desenvolvido individualmente por João Pedro Goulart.

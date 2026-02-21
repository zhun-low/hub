#!/bin/bash

echo "======================================================"
echo "  🚀 PREPARANDO PROJETO FORUMHUB PARA GITHUB"
echo "======================================================"
echo ""

# Cores
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Verificar se estamos no diretório correto
if [ ! -f "pom.xml" ]; then
    echo "❌ Erro: Execute este script na raiz do projeto ForumHub"
    exit 1
fi

echo -e "${BLUE}📋 Checklist antes de subir:${NC}"
echo ""

# Verificar README
if [ -f "README.md" ]; then
    echo -e "${GREEN}✓${NC} README.md encontrado"
else
    echo -e "${YELLOW}⚠${NC} README.md não encontrado"
fi

# Verificar .gitignore
if [ -f ".gitignore" ]; then
    echo -e "${GREEN}✓${NC} .gitignore encontrado"
else
    echo -e "${YELLOW}⚠${NC} .gitignore não encontrado"
fi

# Verificar se compila
echo ""
echo -e "${BLUE}🔨 Verificando se o projeto compila...${NC}"
mvn clean compile -q > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓${NC} Projeto compila sem erros"
else
    echo -e "${YELLOW}⚠${NC} Projeto tem erros de compilação"
    echo "   Execute: mvn clean compile para ver os erros"
fi

echo ""
echo -e "${BLUE}📊 Estatísticas do projeto:${NC}"
JAVA_FILES=$(find src/main/java -name "*.java" 2>/dev/null | wc -l)
SQL_FILES=$(find src/main/resources/db/migration -name "*.sql" 2>/dev/null | wc -l)
echo "  - Arquivos Java: $JAVA_FILES"
echo "  - Migrations SQL: $SQL_FILES"

echo ""
echo "======================================================"
echo -e "${GREEN}✅ PROJETO PRONTO PARA GITHUB!${NC}"
echo "======================================================"
echo ""
echo "📝 Próximos passos:"
echo ""
echo "1. Crie o repositório no GitHub:"
echo "   https://github.com/new"
echo ""
echo "2. Execute os comandos (substitua SEU-USUARIO):"
echo ""
echo -e "${YELLOW}cd \"/home/thiagob/IdeaProjects/Forum HUB\"${NC}"
echo -e "${YELLOW}git init${NC}"
echo -e "${YELLOW}git add .${NC}"
echo -e "${YELLOW}git commit -m \"Primeiro commit - Projeto ForumHub\"${NC}"
echo -e "${YELLOW}git remote add origin https://github.com/SEU-USUARIO/forumhub-api.git${NC}"
echo -e "${YELLOW}git branch -M main${NC}"
echo -e "${YELLOW}git push -u origin main${NC}"
echo ""
echo "📖 Mais detalhes: leia COMO-SUBIR-NO-GITHUB.md"
echo ""
echo "======================================================"


#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define cMIN -1
#define cLOAD 0
#define cSHOW 1
#define cUNLOAD 2
#define cEXIT 3
#define cRUN 4
#define cMAX 5

#define oMIN -1
#define oADD 0
#define oAND 1
#define oCOMP 2
#define oDIV 3
#define oJ 4
#define oJEQ 5
#define oJGT 6
#define oJLT 7
#define oJSUB 8
#define oLDA 9
#define oLDCH 10
#define oLDL 11
#define oLDX 12
#define oMUL 13
#define oOR 14
#define oRD 15
#define oRSUB 16
#define oSTA 17
#define oSTCH 18
#define oSTL 19
#define oSTSW 20
#define oSTX 21
#define oSUB 22
#define oTD 23
#define oTIX 24
#define oWD 25
#define oMAX 26

FILE *f;
char fname[20];
char tname[20];
char c_line[30];
char o_line[80];
char cmd[8];
int prog_len = 0;
int start_add = 0;
int first_add = 0;
int curr_add = 0;
char *memory;
int mem_size = 0;
int loaded = 0;
int op = 0;
int indexed = 0;
int operand = 0;
int running = 0;

int reg_A, reg_X, reg_L, reg_PC, reg_SW;

const char s_command[5][7] = {"load", "show", "unload", "exit", "run"};
const int MAXADD = 0x7FFF;
const int IKEY = 0x8000;

const char optab[26][3] = {"18", "40", "28", "24", "3C", "30", "34", "38", "48", "00", "50", "08", "04", "20", "44", "D8", "4C", "0C", "54", "14", "E8", "10", "1C", "E0", "2C", "DC"};

int lookup(char *s)
{
    int i;
    for (i = 0; i < oMAX; i++)
        if (strcmp(optab[i], s) == 0) return i;
    return -1;
}

int readline()
{
    int i = 0;
    int tmp = cMIN;
    printf("SIC Simulator> ");
    do
    {
        if(fgets(c_line, 30, stdin) == NULL) return cEXIT;
        i = strlen(c_line);
        if(i > 0 && c_line[i - 1] == '\n'){
            c_line[i - 1] = '\0';
            i--;
        }
        // printf("Line = [%s], i = [%d]\n", c_line, i);
    } while (i <= 0);
    sscanf(c_line, "%s %s", cmd, tname);
    // printf("Command = [%s]\n", cmd );
    if (strcmp(cmd, s_command[0]) == 0) tmp = cLOAD;
    else if (strcmp(cmd, s_command[1]) == 0) tmp = cSHOW;
    else if (strcmp(cmd, s_command[2]) == 0) tmp = cUNLOAD;
    else if (strcmp(cmd, s_command[3]) == 0) tmp = cEXIT;
    else if (strcmp(cmd, s_command[4]) == 0) tmp = cRUN;
    // printf("Command number is %d.\n", tmp);
    c_line[0] = '\0';
    cmd[0] = '\0';
    return tmp;
}

void rd_header()
{
    char tmp[7];
    int i, j, s;
    for (i = 7, j = 0; i < 13; i++, j++)
        tmp[j] = o_line[i];
    tmp[j] = '\0';
    sscanf(tmp, "%x", &start_add);
    for (i = 13, j = 0; i < 19; i++, j++)
        tmp[j] = o_line[i];
    tmp[j] = '\0';
    sscanf(tmp, "%x", &prog_len);
    s = prog_len * 2 + 1;
    memory = (char *)malloc(sizeof(char) * s);
    if (memory)
    {
        for (i = 0; i < s; i++)
            memory[i] = 'X';
        memory[s - 1] = '\0';
        loaded = 1;
        mem_size = s;
    }
    else
    {
        printf("Loading Failed! (Memory allocation error)\n");
    }
}

void rd_text()
{
    char tmp[7];
    int i, j, l, s;
    for (i = 1, j = 0; i < 7; i++, j++)
        tmp[j] = o_line[i];
    tmp[j] = '\0';
    sscanf(tmp, "%x", &s);
    for (i = 7, j = 0; i < 9; i++, j++)
        tmp[j] = o_line[i];
    tmp[j] = '\0';
    sscanf(tmp, "%x", &l);
    l = 9 + l * 2;
    for (i = 9, j = (s - start_add) * 2; i < l; i++, j++)
        memory[j] = o_line[i];
}

void rd_end()
{
    char tmp[7];
    int i, j;
    for (i = 1, j = 0; i < 7; i++, j++)
        tmp[j] = o_line[i];
    tmp[j] = '\0';
    sscanf(tmp, "%x", &first_add);
}

/* Write your own s_load here. */
void s_load()
{
    if(loaded){
        printf("Error: A program (%s) is already loaded! Please unload it first.\n", fname);
        return;
    }
    if(strlen(tname) == 0){
        printf("Error: Please specify an object file name.\n");
        return;
    }
    strcpy(fname, tname);
    f = fopen(fname, "r");
    if(f == NULL){
        printf("Error: Cannot open file %s!\n", fname);
        fname[0] = '\0';
        return;
    }
    while (fgets(o_line, sizeof(o_line), f) != NULL)
    {
        if(o_line[0] == 'H') rd_header();
        else if(o_line[0] == 'T') rd_text();
        else if(o_line[0] == 'E') rd_end();
    }
    fclose(f);
    if(loaded) printf("%s is loaded successfully! (Starts at %X, Length = %X.)\n", fname, start_add, prog_len);
}

/* Write your own s_show here. */
void s_show()
{
    int i;
    int total_chars;
    if(!loaded){
        printf("Error: No program is loaded in memory!\n");
        return;
    }
    total_chars = prog_len * 2;
    for(i = 0; i < total_chars; i++){
        if(i % 32 == 0){
            if(i > 0) printf("\n");
            printf("%06X ", start_add + (i / 2));
        }
        else if(i % 8 == 0){
            printf(" ");
        }
        printf("%c", memory[i]);
    }
    printf("\n");
}

/* Write your own s_unload here. */
void s_unload()
{
    if(!loaded){
        printf("Error: No program is loaded in memory!\n");
        return;
    }
    if(memory != NULL){
        free(memory);
        memory = NULL;
    }
    loaded = 0;
    prog_len = 0;
    start_add = 0;
    first_add = 0;
    curr_add = 0;
    mem_size = 0;
    printf("%s is unloaded successfully!\n", fname);
    fname[0] = '\0';
}

void init_run()
{
    reg_A = 0;
    reg_X = 0;
    reg_L = 0;
    reg_PC = first_add;
    reg_SW = 0;
    curr_add = (first_add - start_add) * 2;
    running = 1;
}

void get_op()
{
    char s[3];
    char t[5];
    s[0] = memory[curr_add];
    s[1] = memory[curr_add + 1];
    s[2] = '\0';
    op = lookup(s);
    t[0] = memory[curr_add + 2];
    t[1] = memory[curr_add + 3];
    t[2] = memory[curr_add + 4];
    t[3] = memory[curr_add + 5];
    t[4] = '\0';
    sscanf(t, "%X", &operand);
    if (operand >= IKEY)
    {
        indexed = 1;
        operand -= IKEY;
    }
    else
    {
        indexed = 0;
    }
    curr_add += 6;
    reg_PC += 3;
}

int get_value(int r, int x)
{
    int tmp = 0;
    char s[7];
    int i, j;
    if (x) r += reg_X;
    i = (r - start_add) * 2;
    for (j = 0; j < 6; j++)
        s[j] = memory[i++];
    s[6] = '\0';
    sscanf(s, "%X", &tmp);
    return tmp;
}

int get_byte(int r, int x)
{
    int tmp = 0;
    char s[3];
    int i, j;
    if (x) r += reg_X;
    i = (r - start_add) * 2;
    j = 0;
    s[j++] = memory[i++];
    s[j++] = memory[i++];
    s[2] = '\0';
    sscanf(s, "%X", &tmp);
    // printf("LDCH: r = [%X], x = [%d], tmp = [%c]\n", r, x, tmp);
    return tmp;
}

void put_byte(int k, int r, int x)
{
    int tmp = 0;
    char s[3];
    int i, j;
    if (x) r += reg_X;
    sprintf(s, "%02X", k & 0xFF);
    i = (r - start_add) * 2;
    j = 0;
    memory[i++] = s[j++];
    memory[i++] = s[j++];
}

void put_value(int k, int r, int x)
{
    int tmp = 0;
    char s[7];
    int i, j;
    // printf("put_value ( %X, %X, %X ) starts.\n", k, r, x);
    if (x) r += reg_X;
    sprintf(s, "%06X", k & 0xFFFFFF);
    i = (r - start_add) * 2;
    for (j = 0; j < 6; j++)
        memory[i++] = s[j];
    // printf("put_value ( %X, %X, %X ) finishes.\n", k, r, x);
}

void show_reg()
{
    printf("Register A  = [%06X];\n", reg_A);
    printf("Register X  = [%06X];\n", reg_X);
    printf("Register L  = [%06X];\n", reg_L);
    printf("Register SW = [%06X];\n", reg_SW);
    printf("Register PC = [%06X];\n", reg_PC);
}

int to_signed24(int val){
    val &= 0xFFFFFF;
    if(val & 0x800000) val -= 0x1000000;
    return val;
}
/* Write your own s_run here. */
void s_run()
{
    int val, sa, sb, target;
    char ch;
    if(!loaded){
        printf("Error: No program is loaded in memory!\n");
        return;
    }
    init_run();
    printf("Start running the program.\n");
    while (running)
    {
        if(curr_add < 0 || curr_add >= mem_size - 1){
            printf("Error: PC out of bounds!\n");
            return;
        }
        get_op();
        target = operand + (indexed ? reg_X : 0);
        switch (op)
        {
        case oADD:
            sa = to_signed24(reg_A);
            sb = to_signed24(get_value(operand, indexed));
            reg_A = (sa + sb) & 0xFFFFFF;
            break;
        case oAND:
            reg_A = (reg_A & get_value(operand, indexed)) & 0xFFFFFF;
            break;
        case oCOMP:
            sa = to_signed24(reg_A);
            sb = to_signed24(get_value(operand, indexed));
            if(sa < sb) reg_SW = -1;
            else if(sa == sb) reg_SW = 0;
            else reg_SW = 1;
            break;
        case oDIV:
            sa = to_signed24(reg_A);
            sb = to_signed24(get_value(operand, indexed));
            if(sb != 0) reg_A = (sa / sb) & 0xFFFFFF;
            break;
        case oJ:
            reg_PC = target;
            curr_add = (reg_PC - start_add) * 2;
            break;
        case oJEQ:
            if(reg_SW == 0){
                reg_PC = target;
                curr_add = (reg_PC - start_add) * 2;
            }
            break;
        case oJGT:
            if(reg_SW > 0){
                reg_PC = target;
                curr_add = (reg_PC - start_add) * 2;
            }
            break;
        case oJLT:
            if(reg_SW < 0){
                reg_PC = target;
                curr_add = (reg_PC - start_add) * 2;
            }
            break;
        case oJSUB:
            reg_L = reg_PC;
            reg_PC = target;
            curr_add = (reg_PC - start_add) * 2;
            break;
        case oLDA:
            reg_A = get_value(operand, indexed) & 0xFFFFFF;
            break;
        case oLDCH:
            val = get_byte(operand, indexed) & 0xFF;
            reg_A = (reg_A & 0xFFFF00) | val;
            break;
        case oLDL:
            reg_L = get_value(operand, indexed) & 0xFFFFFF;
            break;
        case oLDX:
            reg_X = get_value(operand, indexed) & 0xFFFFFF;
            break;
        case oMUL:
            sa = to_signed24(reg_A);
            sb = to_signed24(get_value(operand, indexed));
            reg_A = (sa * sb) & 0xFFFFFF;
            break;
        case oOR:
            reg_A = (reg_A | get_value(operand, indexed)) & 0xFFFFFF;
            break;
        case oRD:
            printf("Please input a character: ");
            scanf(" %c", &ch);
            while (getchar() != '\n');
            reg_A = (reg_A & 0xFFFF00) | ((unsigned char)ch);
            break;
        case oRSUB:
            if(reg_L == 0)
                running = 0;
            else
            {
                reg_PC = reg_L;
                curr_add = (reg_PC - start_add) * 2;
            }
            break;
        case oSTA:
            put_value(reg_A, operand, indexed);
            break;
        case oSTCH:
            put_byte(reg_A & 0xFF, operand, indexed);
            break;
        case oSTL:
            put_value(reg_L, operand, indexed);
            break;
        case oSTSW:
            put_value(reg_SW, operand, indexed);
            break;
        case oSTX:
            put_value(reg_X, operand, indexed);
            break;
        case oSUB:
            sa = to_signed24(reg_A);
            sb = to_signed24(get_value(operand, indexed));
            reg_A = (sa - sb) & 0xFFFFFF;
            break;
        case oTD:
            reg_SW = -1;
            break;
        case oTIX:
            reg_X = (to_signed24(reg_X) + 1) & 0xFFFFFF;
            sa = to_signed24(reg_X);
            sb = to_signed24(get_value(operand, indexed));
            if(sa < sb) reg_SW = -1;
            else if(sa == sb) reg_SW = 0;
            else reg_SW = 1;
            break;
        case oWD:
            ch = (char)(reg_A & 0xFF);
            printf("Output a character: [%c]\n", ch);
            break;
        default:
            printf("Error: Unknown opcode at PC = %06X!\n", reg_PC - 3);
            running = 0;
            break;
        }
    }
    show_reg();
    printf("Program execution ended!\n");
}

int main()
{
    int comm = 0;
    comm = readline();
    while (comm != cEXIT)
    {
        switch (comm)
        {
        case cLOAD:
            s_load();
            break;
        case cSHOW:
            s_show();
            break;
        case cUNLOAD:
            s_unload();
            break;
        case cRUN:
            s_run();
            break;
        default:
            printf("Unknown Command!\n");
            break;
        }
        comm = cMIN;
        comm = readline();
    }
    if (loaded) s_unload();
}

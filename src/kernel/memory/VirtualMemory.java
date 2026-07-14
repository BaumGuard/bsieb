package kernel.memory;

public class VirtualMemory {

    public static int getCR2() {
        int cr2=0;
        MAGIC.inline(0x0F, 0x20, 0xD0); //mov e/rax,cr2
        MAGIC.inline(0x89, 0x45); MAGIC.inlineOffset(1, cr2); //mov [ebp-4],eax
        return cr2;
    }


    public static void init() {
        // Allocate memory for the Page Directory and the Page Tables
        int page_dir_base_addr   =
            DynamicRuntime.allignedAllocate( 1024*4 + 1024*1024*4, 4096 );

        int page_table_base_addr = page_dir_base_addr + 4096;

        int page_dir_addr   = page_dir_base_addr;
        int page_table_addr = page_table_base_addr;

        // Initialize the Page Table entries with the pointers to the Page Tables
        for ( int i = 0; i < 1024; i++ ) {
            MAGIC.wMem32( page_dir_addr, page_table_addr | 3 );
            page_dir_addr      +=    4;
            page_table_addr    += 4096;
        }

        page_table_addr = page_table_base_addr;

        // Initialize the Page Tables with the physical addresses
        int physical_addr = 0;
        int n_page_tables = 1024 * 1024 - 1;
        for ( int i = 0; i < n_page_tables; i++ ) {
            if ( i != 0 ) // WARNING: Might lead to crashes!
                MAGIC.wMem32( page_table_addr, physical_addr | 3 );

            page_table_addr +=    4;
            physical_addr   += 4096;
        }


        // Set the base address of the Page Directory (must be alligned to 4 KiB)
        MAGIC.inline(0x8B, 0x45); MAGIC.inlineOffset(1, page_dir_base_addr); //mov eax,[ebp+8]
        MAGIC.inline(0x0F, 0x22, 0xD8); //mov cr3,eax

        // Enable virtual memory
        MAGIC.inline(0x0F, 0x20, 0xC0); //mov eax,cr0
        MAGIC.inline(0x0D, 0x00, 0x00, 0x01, 0x80); //or eax,0x80010000
        MAGIC.inline(0x0F, 0x22, 0xC0); //mov cr0,eax
    }

}

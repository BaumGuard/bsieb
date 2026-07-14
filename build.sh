#!/bin/bash

./compile -u rte -o boot -t ia32 -T nsop src -g

if [ $? == 0 ] && [[ $1 == "run" ]]; then
    qemu-system-i386 -m 32 -boot a -fda BOOT_FLP.IMG
fi

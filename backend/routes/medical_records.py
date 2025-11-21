from fastapi import APIRouter, Depends, HTTPException, Request
from typing import List
from datetime import datetime
import sys
sys.path.append('/app/backend')

router = APIRouter(prefix="/medical-records", tags=["Medical Records"])

# Import from main server file - this will be imported properly
# For now, we'll use placeholders and implement in server.py directly
